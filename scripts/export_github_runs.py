#!/usr/bin/env python3
"""Export completed GitHub Actions runs as the minimal CSV consumed by ci-report.

Network access occurs only when invoked. Export only for repositories you may access.
"""
import argparse
import csv
import datetime as dt
import json
import os
import re
import sys
import urllib.error
import urllib.parse
import urllib.request

REPO = re.compile(r"^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")
WORKFLOW = re.compile(r"^[A-Za-z0-9_.-]+$")


def parse_time(value):
    return dt.datetime.fromisoformat(value.replace("Z", "+00:00"))


def extract_row(run):
    """Approximate wall duration using run_started_at to updated_at; skip missing data."""
    if run.get("status") != "completed" or not run.get("conclusion"):
        return None
    try:
        start = parse_time(run["run_started_at"])
        end = parse_time(run["updated_at"])
        duration = int((end - start).total_seconds())
    except (KeyError, TypeError, ValueError):
        return None
    if duration < 0:
        return None
    return run["conclusion"], duration


def fetch(repo, workflow, limit, token):
    rows = []
    for page in range(1, (limit + 99) // 100 + 1):
        path = f"https://api.github.com/repos/{repo}/actions/workflows/{workflow}/runs"
        url = path + "?" + urllib.parse.urlencode({"status": "completed", "per_page": min(100, limit), "page": page})
        headers = {"Accept": "application/vnd.github+json", "X-GitHub-Api-Version": "2022-11-28", "User-Agent": "engineering-ops-lab"}
        if token:
            headers["Authorization"] = "Bearer " + token
        request = urllib.request.Request(url, headers=headers)
        with urllib.request.urlopen(request, timeout=20) as response:
            runs = json.load(response).get("workflow_runs", [])
        for run in runs:
            row = extract_row(run)
            if row is not None:
                rows.append(row)
            if len(rows) >= limit:
                return rows
        if len(runs) < min(100, limit):
            break
    return rows


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", required=True, help="GitHub repository, e.g. owner/repo")
    parser.add_argument("--workflow", default="ci.yml", help="Workflow filename or numeric ID")
    parser.add_argument("--limit", type=int, default=100, help="Maximum runs to export (1–1000)")
    parser.add_argument("--output", required=True, help="Local output CSV path")
    args = parser.parse_args()
    if not REPO.fullmatch(args.repo) or not WORKFLOW.fullmatch(args.workflow) or not 1 <= args.limit <= 1000:
        parser.error("Invalid repository, workflow or limit (must be 1–1000)")
    try:
        rows = fetch(args.repo, args.workflow, args.limit, os.getenv("GITHUB_TOKEN"))
        if not rows:
            raise ValueError("No completed runs with usable timestamps found")
        with open(args.output, "w", newline="", encoding="utf-8") as out:
            writer = csv.writer(out, lineterminator="\n")
            writer.writerow(["conclusion", "duration_seconds"])
            writer.writerows(rows)
        print(f"Exported {len(rows)} run(s) to {args.output}")
    except (OSError, ValueError, json.JSONDecodeError) as exc:
        print(f"Export failed: {exc}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
