"""Run the existing regression suite against the Maven-built Spring Boot application."""
import functools
import os
import pathlib
import subprocess

ROOT = pathlib.Path(__file__).resolve().parents[1]

def classpath(extra=None):
    entries = [str(ROOT / 'target/classes')]
    entries.extend((ROOT / 'target/runtime-classpath.txt').read_text().strip().split(os.pathsep))
    if extra is not None:
        entries.insert(0, str(extra))
    return os.pathsep.join(entries)

@functools.lru_cache()
def ensure_build():
    if not (ROOT / 'target/runtime-classpath.txt').is_file():
        command = [str(ROOT / 'mvnw.cmd')] if os.name == 'nt' else [str(ROOT / 'mvnw')]
        subprocess.run([*command, '-q', '-DskipTests', 'package', 'dependency:build-classpath',
                        '-Dmdep.outputFile=target/runtime-classpath.txt'], cwd=ROOT, check=True)

def compile_fixture(source, output):
    ensure_build()
    subprocess.run(['javac', '-encoding', 'UTF-8', '--release', '17', '-cp', classpath(),
                    '-d', str(output), str(source)], cwd=ROOT, check=True, capture_output=True)
