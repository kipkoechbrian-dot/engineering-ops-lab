import unittest
from export_github_runs import extract_row

class ExportTests(unittest.TestCase):
    def test_completed_run(self):
        run = {"status": "completed", "conclusion": "success", "run_started_at": "2026-01-01T00:00:00Z", "updated_at": "2026-01-01T00:01:30Z"}
        self.assertEqual(("success", 90), extract_row(run))
    def test_incomplete_or_invalid(self):
        self.assertIsNone(extract_row({"status": "in_progress"}))
        self.assertIsNone(extract_row({"status": "completed", "conclusion": "failure"}))
        self.assertIsNone(extract_row({"status": "completed", "conclusion": "success", "run_started_at": "2026-01-01T01:00:00Z", "updated_at": "2026-01-01T00:00:00Z"}))

if __name__ == "__main__": unittest.main()
