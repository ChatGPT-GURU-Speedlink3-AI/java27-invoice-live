# CGS3-JAVA27 — CI Validation Plan

তারিখ: 2026-12-01 (Asia/Dhaka)

## Workflow review

`.github/workflows/java27.yml` retains a native Java 27 job and now contains a separate `docker-validation` job.

### Native Java job

Expected CI checks:

- checkout with `contents: read`;
- Temurin Java `27` via `actions/setup-java@v4`;
- `javac` compilation;
- Java runtime version;
- `/health` feature 27;
- valid subtotal/total;
- negative, missing, malformed, excessive-discount input;
- frontend HTTP 200.

### Optional Docker job

The separate job:

- builds the current Dockerfile on an Ubuntu GitHub runner;
- runs the image with host publication `127.0.0.1:10000:10000`;
- verifies `/health` reports Java feature 27;
- verifies Docker metadata reports `10001:10001`;
- verifies valid total `1150.00`, negative quantity HTTP 400, and frontend HTTP 200;
- removes the named test container with a shell trap;
- writes `Docker validation: PASS` or `Docker validation: NOT VERIFIED or FAIL` to `$GITHUB_STEP_SUMMARY`.

The Docker test step uses `continue-on-error: true` so native Java validation remains independently visible when Docker validation fails. The summary is the explicit Docker status signal and must be reviewed by the Owner.

## Local evidence versus CI evidence

| Validation | Local Windows | GitHub CI |
|---|---|---|
| Java 27 compile/API | PASS, exit 0 | Configured; not run from this workspace |
| PowerShell harness | PASS, exit 0 | Not required by workflow |
| Docker build/runtime | BLOCKED: Docker absent | Configured as separate optional job |
| Public deployment | Not run | Not configured |

## CI review limitations

- GitHub Actions was not executed in this task.
- Workflow YAML was reviewed statically; remote runner behavior is NOT VERIFIED until an Owner-approved repository push/Actions run.
- No GitHub token, remote, repository, or public automation was created.

## Recommended first CI run

After Owner approval and repository push, inspect these separately:

1. Native `java27` job conclusion and `javaFeature:27` output.
2. Docker job conclusion and its Step Summary line.
3. Any Docker build/runtime logs before considering container readiness.
4. Workflow permissions and generated artifacts before enabling broader automation.
