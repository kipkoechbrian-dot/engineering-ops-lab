# Security and AI-assisted review

This lab proposes a **human-led process**, not a running autonomous agent or a complete security program. Dependabot and dependency review depend on GitHub features and configuration; verify they are actually enabled. Consult your organization's security policy.

## Triage a vulnerability

1. Record the advisory, severity and affected package/version; check the source and whether it applies to the dependency graph.
2. Check whether the affected functionality is reachable in the project's actual use. Distinguish direct and transitive dependencies. Escalate urgent/high-impact findings to the appropriate owner.
3. Compare upgrade or mitigation options and their compatibility risks. Create a focused PR; do not blindly accept generated changes.
4. Run unit and integration tests, review changes, and run the relevant security checks. Document any residual risk or a time-bounded exception.
5. Get human approval under repository policy, merge and monitor the result. Keep a record of decisions and unresolved findings.

## Safe AI assistance

A person may use an approved AI tool to summarize a **public advisory**, propose tests, explain upgrade notes or review a non-sensitive diff. No AI tool is invoked by this repository.

Example prompt (only after removing sensitive information):

> Review the following public advisory and sanitized dependency diff. Summarize affected versions, suggest validation tests and list uncertainty. Do not claim exploitability without evidence and do not propose disabling security checks. A human will verify every statement.

Never put credentials, private source, customer data, or internal logs into an external tool without authorization. Treat generated output as untrusted: verify versions and claims against original advisories, run tests and require human review. If automation is later added, use least privilege, audit logs, bounded actions, explicit approval gates and rollback plans.

`remediation-flow.bpmn` is a conceptual, non-executable BPMN diagram. It is not deployed to Camunda 8 and does not perform the work automatically.
