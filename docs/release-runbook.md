# Manual release runbook

The `Manual release` workflow is designed for a GitHub repository with `main` as its default branch. It only runs its verification job when dispatched from `main`. It accepts an existing `vMAJOR.MINOR.PATCH` tag, checks that it points to a commit in main's history, checks that the tag matches the root Maven version, then builds/tests that tagged source. A separate job downloads the verified JAR and creates a GitHub release through the `release` environment.

## Before using

- Verify CI on the intended commit and protect main and version tags.
- Create the `release` environment and configure required human reviewers and any other protection rules supported by your GitHub plan. Merely naming the environment does **not** guarantee approval.
- Grant workflow permissions as required and limit who may dispatch workflows or create/move tags. Consider signed and immutable tags, artifact attestations and full-SHA action pins.
- Never place credentials in repository files or workflow logs. Test in a non-production repository first.

## Example

1. Update the Maven version if needed, review and merge to `main`.
2. Create and push an appropriate tag on the desired commit (for the initial version, `v0.1.0`). Follow your team's signing and permissions policy.
3. In **Actions → Manual release → Run workflow**, select `main` and enter the existing tag.
4. Review and approve the `release` environment when prompted. If your plan/settings do not provide approvals, stop and apply an alternative manual gate.
5. Verify the release notes and JAR. If anything fails, investigate and follow your team's rollback/release-correction process; GitHub releases do not deploy the application.

Tags are not inherently immutable and the workflow is a learning example, not a hardened supply-chain solution. Protect tags against moves/deletion. Test the entire process in your repository before trusting it.
