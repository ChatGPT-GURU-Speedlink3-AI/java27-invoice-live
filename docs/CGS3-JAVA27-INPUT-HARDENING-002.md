# CGS3-JAVA27-INPUT-HARDENING-002

Date: 2026-12-01 (Asia/Dhaka)
Baseline: `cf9e5b5d3ada88ab8b53b39de425472eb61cc550`
Scope: frontend input protection, result integrity, async request safety, regression tests and documentation.

## Owner requirements

The invariant is: **Invalid Input → No Calculation → No Stale Result → Clear Error Message**. Existing Java 27, BigDecimal arithmetic, unit rules, CI and Render Free configuration remain in scope. No Windows, Docker, WSL, WordPress or deployment change is authorized by this task.

## Root cause analysis

The previous frontend `validate()` wrote an error to `#status` and returned, but did not clear the prior successful result values. It also had no request cancellation or sequence guard. Therefore a previous response could remain visible while the current input was invalid, and a slow response could potentially race with newer input.

The backend already rejected explicit signs through its strict decimal regular expressions, enforced unit-specific quantity rules and used `BigDecimal`; no backend change was required.

## Files changed

- `web/index.html` — raw-value validation, stale-result clearing, input-change handling, AbortController and request sequencing.
- `tests/test-invoice.ps1` — explicit positive-sign and three-decimal regression cases.
- `.github/workflows/java27.yml` — matching mandatory Java and optional Docker CI assertions.
- `README.md` — validation, stale-result and backend-enforcement documentation.
- `docs/CGS3-JAVA27-INPUT-HARDENING-002.md` — this evidence report.

## Before/after behavior

Before: an invalid negative price could show an error while the previous successful amount remained visible.
After: any input change cancels a pending request, clears all result fields to `—`, disables Calculate while invalid and displays the validation error. A successful response is accepted only when it belongs to the current request sequence. API errors also clear results.

## Input validation matrix

| Input | Rule | Backend result |
|---|---|---|
| `pcs` quantity | nonnegative whole number | HTTP 200 if valid; 400 otherwise |
| measurement quantity | nonnegative decimal, max 2 fraction digits | HTTP 200 if valid; 400 otherwise |
| `+5`, `-5` | explicit signs rejected | HTTP 400 |
| price/discount | nonnegative decimal, max 2 fraction digits and existing maxima | HTTP 200 if valid; 400 otherwise |
| invalid unit | only `pcs`, `kg`, `g`, `lb`, `L` | HTTP 400 |
| discount > subtotal | rejected | HTTP 400 |
| omitted unit | backward-compatible default | `pcs` |

## Stale result and async protection

`input` events cover typing, paste, drag/drop, autofill and programmatic value changes that dispatch the event; validation does not depend only on keydown/keypress. Normal editing and accessibility keys remain available. `AbortController` cancels the previous fetch, while a monotonically increasing request ID prevents any older response from updating the DOM even if cancellation races with completion.

## Backend security review

`src/InvoiceServer.java` was inspected and not modified. Existing strict allowlisting, `pcs` default, signed-value rejection, unit-specific quantity regexes, numeric maxima, discount boundary, BigDecimal arithmetic, CORS and security headers remain in place.

## Test commands and actual outputs

Java 27 compilation:

```powershell
javac -encoding UTF-8 -d out src/InvoiceServer.java
```

Result: Temurin `27.0.1.1`; compile exit `0` after this scoped change.

Expanded native harness command:

```powershell
.\tests\test-invoice.ps1 -BaseUrl http://127.0.0.1:18080
```

Actual result: 21 cases PASS, harness exit `0`; server bound to `127.0.0.1`, stopped after testing, and no test-port listener remained. Cases included frontend/health/valid calculation, legacy default `pcs`, integer pieces, fractional pieces `400`, decimal `kg/g/lb/L`, three-decimal measurement `400`, explicit encoded `+` quantity/price/discount `400`, negative values `400`, invalid unit `400`, missing/malformed input and discount-over-subtotal `400`.

Frontend JavaScript extracted from `web/index.html` and checked with Node `--check`; exit `0`.

The frontend stale-result, API-error clearing and rapid-race behavior require browser execution. Browser automation was unavailable in this run, so those UI cases remain NOT VERIFIED; static markers and Node syntax are not a substitute for visual/browser execution.

## Known limitations

- Browser number controls may normalize some typed characters before JavaScript sees them; backend validation remains authoritative.
- An `input` event is required for programmatic changes to be observed; code that mutates `.value` without dispatching an event cannot notify the page.
- No public backend or WordPress content change is part of this task.

## Git and publication

No push or deployment is authorized under this task. Stage only the task-related files after local tests pass. Existing historical/unrelated untracked reports must remain untouched.

## Render and WordPress

`render.yaml` must retain `autoDeployTrigger: off`; Render deployment is not part of this local validation. WordPress iframe verification is NOT VERIFIED unless browser tooling executes it; no WordPress content edit is required.
