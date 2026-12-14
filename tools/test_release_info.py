import os
import subprocess
import tempfile
import unittest
from pathlib import Path

from release_info import build_info, notes_for, previous_release


class ReleaseInfoTest(unittest.TestCase):
    def test_version_codes_and_names(self):
        sha = "a" * 40
        dev = build_info("1.1.0", "development", sha, 26)
        stable = build_info("1.1.0", "stable", sha, 26)
        self.assertEqual(dev["version"], "1.1.0-aaaaaaaaaaaa")
        self.assertEqual(dev["tag"], "v1.1.0-aaaaaaaaaaaa")
        self.assertEqual(stable["tag"], "v1.1.0")
        self.assertLess(26, dev["code"])
        self.assertLess(dev["code"], stable["code"])
        self.assertLess(stable["code"], build_info("1.1.0", "development", sha, 27)["code"])
        with self.assertRaises(ValueError):
            build_info("1.1", "stable", sha, 26)

    def test_changelog_uses_published_ancestors(self):
        original = Path.cwd()
        with tempfile.TemporaryDirectory() as directory:
            try:
                os.chdir(directory)
                def git(*args):
                    return subprocess.check_output(["git", *args], text=True).strip()
                def commit(message):
                    git("commit", "--allow-empty", "-m", message)
                    return git("rev-parse", "HEAD")
                git("init", "-q")
                git("config", "user.name", "A2P CI")
                git("config", "user.email", "ci@example.invalid")
                first = commit("Initial release")
                git("tag", "v1.0.0")
                second = commit("Native volume")
                git("tag", "debug-9-1")
                commit("Native shade")
                git("tag", "debug-10-1")
                head = commit("Root restart")
                git("tag", "v1.1.0-" + head[:12])
                published = [
                    dict(tagName="v1.0.0", isDraft=False, isPrerelease=False),
                    dict(tagName="debug-9-1", isDraft=False, isPrerelease=True),
                    dict(tagName="debug-10-1", isDraft=True, isPrerelease=True),
                    dict(tagName="v1.1.0-" + head[:12], isDraft=False, isPrerelease=True),
                ]
                self.assertEqual(previous_release(published, "development", head), ("debug-9-1", second))
                self.assertEqual(previous_release(published, "stable", head), ("v1.0.0", first))
                dev = notes_for(build_info("1.1.0", "development", head, 4), "development", published)
                self.assertIn("Native shade", dev)
                self.assertIn("Root restart", dev)
                self.assertNotIn("Native volume", dev)
                stable = notes_for(build_info("1.1.0", "stable", head, 4), "stable", published)
                self.assertIn("Native volume", stable)
                self.assertNotIn("Initial release", stable)
            finally:
                os.chdir(original)


if __name__ == "__main__":
    unittest.main()

