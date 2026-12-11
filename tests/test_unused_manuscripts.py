"""Inventory persistence, version conflicts, backups and account isolation."""
import base64
import datetime
from test_system import ApiTestCase


class UnusedManuscriptsTest(ApiTestCase):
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
