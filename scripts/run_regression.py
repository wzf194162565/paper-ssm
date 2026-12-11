"""Run existing isolated HTTP regression modules against the Maven build."""
import argparse
import concurrent.futures
import os
import pathlib
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--jobs', type=int, default=2)
    parser.add_argument('--mysql', action='store_true')
    parser.add_argument('--pattern', default='test_*.py')
    args = parser.parse_args()
    if not (ROOT / 'target/runtime-classpath.txt').is_file():
        parser.error('Build first: mvnw test package dependency:build-classpath -Dmdep.outputFile=target/runtime-classpath.txt')
    logs = ROOT / '.test-data/regression-logs'
    logs.mkdir(parents=True, exist_ok=True)
    environment = dict(os.environ, PYTHONIOENCODING='utf-8', JAVA_TOOL_OPTIONS='-XX:TieredStopAtLevel=1')
    environment['RUN_MYSQL_TESTS'] = '1' if args.mysql else '0'
    modules = sorted(path.name for path in (ROOT / 'tests').glob(args.pattern))
    def run(module):
        log = logs / (module + '.log')
        with log.open('w', encoding='utf-8') as output:
            result = subprocess.run([sys.executable, '-m', 'unittest', 'discover', '-s', 'tests', '-p', module, '-v'],
                                    cwd=ROOT, env=environment, stdout=output, stderr=subprocess.STDOUT)
        return module, result.returncode, log
    failed = []
    with concurrent.futures.ThreadPoolExecutor(max_workers=max(1,args.jobs)) as executor:
        for future in concurrent.futures.as_completed([executor.submit(run,module) for module in modules]):
            module,code,log=future.result()
            print(('FAIL' if code else 'PASS')+' '+module,flush=True)
            if code:
                failed.append(module)
                print(log.read_text(encoding='utf-8')[-5000:],flush=True)
    print(f'{len(modules)-len(failed)}/{len(modules)} modules passed; logs: {logs}',flush=True)
    return bool(failed)

if __name__ == '__main__':
    raise SystemExit(main())
