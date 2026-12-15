# Engineering Ops Lab

A small, hands-on engineering productivity project: a Java/Maven multi-module repository, a CI metrics reporter, GitHub Actions workflows, dependency-update configuration and a human-reviewed release process.

This is a **portfolio learning project**, not a Camunda product or production deployment. It was built with AI assistance and is intended to be read, tested and extended by its owner. The BPMN diagram is a non-executable process design; there is no Camunda engine integration or autonomous AI agent in this repository.

## What it demonstrates

- **Java 17 and Maven:** `ci-core` validates and summarizes runs; `ci-report` provides a runnable CLI.
- **Metrics:** counts, success rate, and p50/p95 wall-duration estimates from a narrow CSV format.
- **CI:** GitHub Actions builds/tests both modules, tests the Python exporter and saves JUnit XML.
- **Dependency hygiene:** Dependabot configuration for Maven, GitHub Actions and Docker; PR dependency review when the GitHub feature is available.
- **Release automation:** manual dispatch validates a version tag and its main-branch ancestry, rebuilds/tests it, and publishes an artifact through a `release` environment. Approval protection must be configured separately.
- **Security & AI workflow:** a documented vulnerability-triage and AI-assisted review process with human approval—not an autonomous fix bot.
- **Docker:** multi-stage image runs the report as a non-root user.
- **BPMN:** conceptual security-remediation workflow; see `docs/remediation-flow.bpmn`.

## Project layout

```text
ci-core/                 Java metric calculation and unit tests
ci-report/               Java command-line application and test
scripts/                 GitHub Actions run exporter and Python tests
examples/                Fictional sample input
.github/workflows/       CI, dependency review, manual release
.github/dependabot.yml    Scheduled dependency update configuration
docs/                    Metrics, security/AI and release runbooks; BPMN diagram
Dockerfile               Multi-stage image
```

## Run locally

Requirements: **JDK 17**, Maven 3.9+ and Python 3.8+. No GitHub account or token is needed for the sample.

```bash
mvn --batch-mode --no-transfer-progress clean verify
python3 -m unittest discover -s scripts -p 'test_*.py' -v
java -jar ci-report/target/ci-report.jar examples/workflow-runs.csv
```

Expected sample output:

```text
CI workflow report
Runs: 7 | Success: 4 | Failed: 2 | Other: 1
Success rate: 66.7% (success / (success + failed))
Duration (seconds): p50=145 | p95=320
```

The sample rows are fictional. They are not performance claims.

### Docker (optional)

```bash
docker build -t engineering-ops-lab .
docker run --rm -v "$(pwd)/examples:/data:ro" engineering-ops-lab /data/workflow-runs.csv
```

Docker builds have not been verified in every environment; ensure the file is readable by container user 10001.

## Report on a repository you can access

After publishing this project and allowing CI runs to complete, export them using the workflow filename. For a private repository, provide a short-lived GitHub token with appropriate **Actions read** and metadata permissions through the environment; never commit it. Public repositories may work without a token, subject to rate limits.

```bash
python3 scripts/export_github_runs.py --repo OWNER/REPO --workflow ci.yml --limit 100 --output runs.csv
java -jar ci-report/target/ci-report.jar runs.csv
```

`OWNER/REPO` is a placeholder: replace it with your actual repository. API export only happens when explicitly run. Durations approximate `updated_at - run_started_at`; retries, GitHub timestamp semantics and missing data can affect the numbers. See [metrics definitions](docs/metrics.md).

## GitHub setup

1. Create a repository, push the project, and allow GitHub Actions to run. Verify the `CI` workflow in the Actions tab.
2. Enable dependency graph and Dependabot alerts/security updates where available. Dependabot update PRs are configured, but repository settings and feature availability affect operation. Dependency review on pull requests requires the relevant GitHub feature; check its availability for your repository and plan. Do not disable security controls merely to make the build green.
3. Configure a protected `release` environment with required reviewers and restrict who can create tags or dispatch workflows. Availability of environment protection rules depends on the GitHub plan and repository visibility. Without that configuration **there is no manual approval gate**. See [release runbook](docs/release-runbook.md).
4. Protect the default branch with reviews and required checks if your plan supports it. Pin third-party GitHub Actions to verified full commit SHAs and pin container images by digest before production use; the sample uses version tags for readability.
5. Test an update PR and a release in a **test repository**, then document results. No GitHub workflow, Docker build, external API integration or release has been verified merely by creating this repository.

## Further reading

- [Metric definitions and limitations](docs/metrics.md)
- [AI-assisted vulnerability triage and human controls](docs/security-and-ai.md)
- [Release runbook](docs/release-runbook.md)

## Scope and limitations

This is a small demonstration, not evidence of leading an organization-wide transformation or operating a large production platform. No AI model is called by the code. There is no autonomous vulnerability remediation, DORA measurement, production deployment, or actual Camunda integration. Authentication, network limits and GitHub settings vary. Review and test everything before reuse.
