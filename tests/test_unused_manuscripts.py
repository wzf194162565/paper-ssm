"""Inventory persistence, version conflicts, backups and account isolation."""
import base64
import datetime
import io
import json
import urllib.parse
import urllib.request
import urllib.error
import uuid
import zipfile
from test_system import ApiTestCase


class UnusedManuscriptsTest(ApiTestCase):
    def test_manuscript_files_versions_backup_and_isolation(self):
        self.setup_account()
        path = '/api/unused-manuscripts'
        payload = dict(title='Inventory article', writer='Writer', writtenAt=datetime.date.today().isoformat(),
                       costAmount='20', status='待售')
        record = self.call('POST', path, payload, expected=201)
        endpoint = path + '/' + record['id'] + '/files'
        content = b'%PDF-1.4\nInventory manuscript\n%%EOF'
        token = str(uuid.uuid4())

        def upload(version, data=content, expected=201, upload_id=token):
            request = urllib.request.Request(self.base + endpoint, data=data, method='POST', headers={
                'Content-Type':'application/octet-stream', 'X-CSRF-Token':self.csrf,
                'X-Paper-Version':str(version), 'X-Upload-Id':upload_id,
                'X-File-Name':urllib.parse.quote('库存稿件.pdf'), 'X-File-Note':urllib.parse.quote('初稿')})
            try:
                response = self.client.open(request)
            except urllib.error.HTTPError as error:
                response = error
            with response:
                result = json.loads(response.read())
                self.assertEqual(expected, response.code, result)
                return result

        upload(record['version'], b'not pdf', 400)
        record = upload(record['version'])
        self.assertEqual(1, len(record['files']))
        retried = upload(1)  # Retry does not create another revision.
        self.assertEqual(record['version'], retried['version'])
        self.assertEqual([f['id'] for f in record['files']], [f['id'] for f in retried['files']])
        file_id = record['files'][0]['id']
        self.assertEqual(content, self.call('GET', endpoint + '/' + file_id, raw=True))
        upload(1, expected=409, upload_id=str(uuid.uuid4()))
        record = upload(record['version'], upload_id=str(uuid.uuid4()))
        self.assertEqual([1, 2], [f['revision'] for f in record['files']])
        self.assertNotIn(content, next(self.data.rglob(file_id + '.bin')).read_bytes())
        backup = self.call('GET', '/api/backup', raw=True)
        with zipfile.ZipFile(io.BytesIO(backup)) as archive:
            self.assertEqual(3, len(archive.namelist()))
        self.csrf = self.register_account({'username':'file-other', 'password':'Other-password-2026'})['csrf']
        self.call('GET', endpoint + '/' + file_id, expected=404)
        upload(record['version'], expected=404, upload_id=str(uuid.uuid4()))
        self.csrf = self.call('POST', '/api/login', {'username':'test-user', 'password':'Test-password-2026'})['csrf']
        request = urllib.request.Request(self.base + '/api/restore-archive', data=backup, headers={
            'Content-Type':'application/octet-stream', 'X-CSRF-Token':self.csrf,
            'X-Backup-Password':'Test-password-2026'})
        with self.client.open(request) as response:
            self.assertEqual(200, response.code)
        self.process.terminate(); self.process.wait(timeout=30); self.reset_client(); self.start_server()
        self.csrf = self.call('POST', '/api/login', {'username':'test-user', 'password':'Test-password-2026'})['csrf']
        restored = self.call('GET', path)[0]
        self.assertEqual(2, len(restored['files']))
        self.assertEqual(content, self.call('GET', endpoint + '/' + restored['files'][0]['id'], raw=True))
        self.call('DELETE', path + '/' + restored['id'], {'version':restored['version']})
        self.call('GET', endpoint + '/' + restored['files'][0]['id'], expected=404)
        self.assertEqual([], list(self.data.rglob('*.bin')))

    def test_inventory_crud_backup_restart_and_isolation(self):
        self.setup_account()
        path = '/api/unused-manuscripts'
        payload = dict(title='待售文章', writer='写作老师', writtenAt=datetime.date.today().isoformat(),
                       costAmount='1500.50', journals='期刊甲：已拒稿\n期刊乙：已撤稿',
                       reason='客户取消', notes='适合图书馆方向', status='待售')
        self.assertEqual([], self.call('GET', path))
        for changes in [dict(title=''), dict(writer=''), dict(writtenAt='2999-01-01'),
                        dict(costAmount='-1'), dict(costAmount='0.001'), dict(status='不存在')]:
            self.call('POST', path, {**payload, **changes}, expected=400)
        record = self.call('POST', path, payload, expected=201)
        self.assertEqual(150050, record['costCents'])
        self.assertEqual([], self.call('GET', '/api/papers'))
        backup = self.call('GET', '/api/backup', raw=True)
        record = self.call('PUT', path + '/' + record['id'], {**payload, 'status':'已售出', 'version':record['version']})
        self.call('PUT', path + '/' + record['id'], {**payload, 'version':1}, expected=409)
        self.call('POST', '/api/restore', {'backup':base64.b64encode(backup).decode(), 'password':'Test-password-2026'})
        self.assertEqual('待售', self.call('GET', path)[0]['status'])
        self.process.terminate(); self.process.wait(timeout=30); self.reset_client(); self.start_server()
        self.csrf = self.call('POST', '/api/login', {'username':'test-user', 'password':'Test-password-2026'})['csrf']
        record = self.call('GET', path)[0]
        self.assertEqual(payload['journals'], record['journals'])
        self.csrf = self.register_account({'username':'inventory-other', 'password':'Other-password-2026'})['csrf']
        self.assertEqual([], self.call('GET', path))
        self.call('DELETE', path + '/' + record['id'], {'version':record['version']}, expected=404)
        self.csrf = self.call('POST', '/api/login', {'username':'test-user', 'password':'Test-password-2026'})['csrf']
        self.call('DELETE', path + '/' + record['id'], {'version':record['version']})
        self.assertEqual([], self.call('GET', path))
