"""Bounded retries for transient Windows file replacement failures."""
from java_runtime import classpath, ensure_build, compile_fixture
import pathlib
import subprocess
import tempfile
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]


class VaultRetryTest(unittest.TestCase):
    def test_transient_persistent_unrelated_and_interrupted_file_operations(self):
        with tempfile.TemporaryDirectory() as directory:
            subprocess.run(['javac', '-cp', classpath(), '-encoding', 'UTF-8', '--release', '17', '-d', directory,
                            
                            str(ROOT / 'tests/VaultRetryFixture.java')], check=True, capture_output=True)
            subprocess.run(['java', '-cp', classpath(directory), 'com.zhixu.VaultRetryFixture'], check=True, capture_output=True, timeout=30)
