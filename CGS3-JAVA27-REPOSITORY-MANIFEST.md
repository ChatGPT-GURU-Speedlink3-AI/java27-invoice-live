# CGS3-JAVA27 — Repository Manifest

তারিখ: 2026-12-01 (Asia/Dhaka)

## Intended initial tracked files

| Path | Purpose | Initial publication decision |
|---|---|---|
| `.github/workflows/java27.yml` | Native Java 27 CI plus isolated optional Docker validation | Include after Owner workflow approval |
| `.gitignore` | Prevent build/log/archive/local-env tracking | Include |
| `.dockerignore` | Reduce Docker context and exclude local/audit artifacts | Include |
| `src/InvoiceServer.java` | Java 27 HTTP API | Include |
| `web/index.html` | Server-served frontend | Include |
| `tests/test-invoice.ps1` | Local Windows API smoke tests | Include |
| `Dockerfile` | Java 27 container build | Include |
| `render.yaml` | Manual-deploy-only Render blueprint | Include only if Render path is Owner-approved |
| `README.md` | User/developer setup and API contract | Include |
| `CGS3-JAVA27-GOVERNANCE-CHECK.md` | Governance decisions | Owner review before public inclusion |
| `CGS3-JAVA27-SECURITY-REPORT.md` | Static security findings | Owner review before public inclusion |
| `CGS3-JAVA27-GITHUB-READINESS.md` | Publication readiness | Owner review before public inclusion |
| `CGS3-JAVA27-CI-VALIDATION-PLAN.md` | CI behavior and limitations | Owner review before public inclusion |

## Review-before-stage files

These are not required to run the application and should be staged only if the Owner wants a full audit history:

`CGS3-JAVA27-AUDIT.md`, `CGS3-JAVA27-CODEX-003-FINAL.md`, `CGS3-JAVA27-CODEX-004-FINAL.md`, `CGS3-JAVA27-CODEX-005-FINAL.md`, `CGS3-JAVA27-CODEX-006-FINAL.md`, `CGS3-JAVA27-CODEX-008-FINAL.md`, `CGS3-JAVA27-DIFF-REVIEW.md`, `CGS3-JAVA27-DOCKER-ACCEPTANCE.md`, `CGS3-JAVA27-ENVIRONMENT-RECOVERY.md`, `CGS3-JAVA27-FINAL-STATUS.md`, `CGS3-JAVA27-OWNER-DECISION-REPORT.md`, `CGS3-JAVA27-RUNTIME-ACCEPTANCE.md`, `CGS3-JAVA27-TEST-RESULTS.md`, and `JDK-27-Download-Official-Link.md`.

## Must exclude

- `out/`
- `*.class`
- `*.log`
- `*.tmp`
- `*.zip`
- `.env` and `.env.*` except a deliberately approved `.env.example`
- Any password, token, API key, private key, credential file, local IDE state, or machine-specific configuration

The ignore rules now cover these categories. This is an exclusion policy, not evidence that a future manual `git add -f` is safe.

## Current local artifacts observed

The workspace currently contains `out\InvoiceServer.class` and several `runtime-*`/`codex*` logs from prior local tests. They remain untouched as local evidence and must not be staged.

## License and community metadata

- No `LICENSE` file exists.
- No `CONTRIBUTING.md` or `CODE_OF_CONDUCT.md` exists.
- Governance references CGS3 AI Community and Owner approval, but public community automation is not enabled.
- Repository name, visibility, license, community policy, and organization URL remain Owner decisions.
