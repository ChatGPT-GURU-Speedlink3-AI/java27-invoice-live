# CGS3-JAVA27 — GitHub Readiness Review

তারিখ: 2026-12-01 (Asia/Dhaka)

## Readiness decision

**Conditionally GitHub-ready for Owner review.** The native Java 27 application and local PowerShell harness are verified. Docker remains local-environment BLOCKED, but CI-side Docker validation is separated and reports its own status.

No Git repository was initialized, no remote was created, no push was performed, and no public deployment was attempted.

## Verified application state

- Eclipse Temurin `27.0.1.1+4` verified.
- Current source compiles with `javac -encoding UTF-8 -d out src\InvoiceServer.java`, exit `0`.
- Full `tests\test-invoice.ps1 -BaseUrl http://127.0.0.1:18080` exits `0`.
- HTTP 200: frontend, health, valid invoice.
- HTTP 400: negative quantity/price/discount, excessive discount, missing input, malformed numeric input.
- Direct Java default binds to `127.0.0.1`; Docker image explicitly uses `0.0.0.0` internally.
- Server was stopped after testing; no local test listener remained.

## Source and security review

- `BigDecimal` is authoritative for monetary calculation.
- Query keys are allowlisted; duplicate, malformed, missing, negative, oversized, and over-discount inputs are rejected.
- No arbitrary Java source execution, shell invocation, `ProcessBuilder`, credentials, or API keys were found in the reviewed application files.
- CORS is exact-origin allowlist based and disabled for unlisted origins.
- Responses include `no-store`, `nosniff`, `no-referrer`, and CSP headers.
- Dockerfile uses a numeric non-root user `10001:10001`.
- Application is educational only; authentication, payments, ledger storage, rate limiting, and production monitoring are outside scope.

## Repository contents to publish after approval

Include source, frontend, tests, Dockerfile, Render blueprint, workflow, `.gitignore`, `.dockerignore`, README, and the owner-approved governance/security documentation. Exclude generated `out\`, `*.class`, local runtime logs, and temporary acceptance artifacts unless the Owner explicitly wants an evidence bundle.

Before publication, review whether historical `CGS3-*` reports and local `codex*/runtime-*` logs should remain in the public repository; logs are not required for application execution and may disclose local test timing/process details.

## GitHub publication procedure — Owner-controlled

1. Owner creates or selects the intended GitHub repository and confirms owner/org name.
2. Owner decides repository visibility and license; no license is inferred here.
3. Owner reviews the five archive/current provenance differences and current workspace changes.
4. Owner reviews workflow permissions and approves the separate optional Docker job.
5. Owner initializes Git only inside `C:\WP\java27-invoice-live`, adds an approved file set, and commits.
6. Owner adds the approved remote and performs the first push.
7. Owner verifies Actions results, especially Java native PASS and Docker job summary.
8. Owner separately approves any Render/WordPress/public deployment action.

No step above was executed in this task.

## Remaining Owner gates

- Repository creation, remote URL, visibility, and license.
- Whether historical reports/logs are public.
- GitHub Actions activation and optional Docker job policy.
- Public deployment, hosting plan, billing, domain, HTTPS, rate limiting, and monitoring.
- WordPress iframe publication and community-site integration.
- Any public community automation.
