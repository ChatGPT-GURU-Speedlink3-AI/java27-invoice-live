# Speedlink3 — Java 27 Live Invoice API

A **real Java 27** web service for a WordPress Java tutorial. Visitors choose quantity, price and discount; Java `BigDecimal` executes the calculation and the server returns JSON. **This is not an arbitrary Java source-code runner**. JavaScript only calls the API and renders the response.

## Output

`GET /api/invoice?quantity=5&price=250&discount=100` (omitted `unit` defaults to `pcs`)

```json
{"quantity":5,"unitPrice":250,"subtotal":1250.00,"discount":100,"total":1150.00,"engine":"Java","javaFeature":27}
```

`GET /health` reports the actual runtime `javaFeature` and `javaVersion`. The server refuses to start under Java <27, except when ALLOW_OLD_JAVA_FOR_TESTS=1 is explicitly set for local syntax checks. **Never set that variable in production.**

## Learning Lab documentation

বাংলা learning path শুরু করতে দেখুন:

- [Getting Started](docs/GETTING-STARTED-BN.md)
- [Java Fundamentals](docs/JAVA-FUNDAMENTALS-BN.md)
- [JDK 27 Installation](docs/JDK27-INSTALLATION-BN.md)
- [Hello World Practical](docs/HELLO-WORLD-PRACTICAL-BN.md)
- [Invoice API Walkthrough](docs/INVOICE-API-WALKTHROUGH-BN.md)
- [Testing and CI](docs/TESTING-AND-CI-BN.md)
- [Troubleshooting](docs/TROUBLESHOOTING-BN.md)
- [Security and Limitations](docs/SECURITY-AND-LIMITATIONS.md)
- [References and Evidence](docs/REFERENCES-AND-EVIDENCE.md)
- [Input Hardening Evidence](docs/CGS3-JAVA27-INPUT-HARDENING-002.md)

Publication drafts are kept separately under `publication/` and are not automatically pushed or published.

## Deploy using Render (optional, not verified here)

1. Create a new **public** GitHub repository and upload all files in this folder, including `.github/workflows/java27.yml`.
2. Sign in to https://dashboard.render.com/ and choose **New > Blueprint**. Select your GitHub repository; review the `render.yaml` settings; choose the Free plan where offered.
3. After the deployment becomes live, open `https://YOUR-SERVICE.onrender.com/health` and verify `javaFeature:27`.
4. Open `https://YOUR-SERVICE.onrender.com/` to see and use the Java-served demo.
5. In your WordPress Gutenberg **Custom HTML** block, paste the iframe below, replacing the actual service URL. No `fetch` CORS issues occur because the iframe page and API share the same origin.

```html
<iframe src="https://YOUR-SERVICE.onrender.com/" title="Java 27 Live Invoice Calculator" width="100%" height="510" loading="lazy" style="border:1px solid #ddd;border-radius:8px" referrerpolicy="no-referrer"></iframe>
```

**Free hosting limits:** Render Free web services sleep after inactivity and have limits; check current Render docs before production use. No billing or account setup has been executed by this package.

## Local run with Java 27

```sh
javac -encoding UTF-8 -d out src/InvoiceServer.java
java -cp out InvoiceServer
```

Direct Java execution binds to `127.0.0.1` by default. Open http://127.0.0.1:8080/ and http://127.0.0.1:8080/health.

For the container, `BIND_ADDRESS=0.0.0.0` is set inside the image so the published container port is reachable. Keep the Docker host binding local, for example: `docker run --rm -e PORT=10000 -p 127.0.0.1:10000:10000 sl3-java27-invoice-api`.

## API documentation

### `GET /health`

Returns:

```json
{"status":"ok","javaVersion":"...","javaFeature":27}
```

### `GET /api/invoice`

Required query parameters:

- `quantity`: nonnegative decimal, maximum 10000, maximum 2 fraction digits
- `price`: nonnegative decimal, maximum 1000000, maximum 2 fraction digits
- `discount`: nonnegative decimal, maximum 1000000000, maximum 2 fraction digits

Optional `unit` is strictly allowlisted to `pcs`, `kg`, `g`, `lb`, or `L`. `pcs` accepts nonnegative whole-number quantities only; measurement units accept nonnegative decimals with at most 2 fraction digits. The JSON response includes the selected `unit`, and quantities are formatted without unnecessary trailing zeroes.

The frontend and backend both reject empty, malformed, non-finite, out-of-range and explicit `+`/`-` signed numeric values. Frontend validation clears stale results immediately when inputs change or become invalid; backend validation remains authoritative and returns HTTP 400 for rejected requests. Requests are abortable and sequenced so a slow older response cannot overwrite newer input results.

Example:

```sh
curl 'http://localhost:8080/api/invoice?quantity=5&price=250&discount=100'
```

Response:

```json
{"quantity":5,"unitPrice":250,"subtotal":1250.00,"discount":100,"total":1150.00,"engine":"Java","javaFeature":27}
```

Invalid and missing inputs return HTTP 400 JSON. Server failures return HTTP 500 JSON. Method errors return HTTP 405.

## CORS

Same-origin use is the default and requires no CORS configuration. For an explicit cross-origin frontend, set an exact origin allowlist, for example:

```sh
CORS_ALLOWED_ORIGINS=https://app.example.com,https://admin.example.com java -cp out InvoiceServer
```

Do not use wildcard origins for authenticated or sensitive deployments.

## Test instructions

With Java 27 installed:

```powershell
Set-Location .\java27-invoice-live
javac -encoding UTF-8 -d out src/InvoiceServer.java
$env:PORT="8080"
java -cp out InvoiceServer
```

From another terminal:

```powershell
.\tests\test-invoice.ps1
```

GitHub Actions compiles with Java 27 and checks valid values plus negative, missing, malformed, and discount-over-subtotal cases.

## Integration modes

- **Standalone HTML:** serve this project's `web/index.html` from the Java server.
- **WordPress iframe:** use the HTTPS service origin in an iframe. No plugin is required.
- **React / Next.js:** use a same-origin API proxy or configure exact `CORS_ALLOWED_ORIGINS`.
- **Android HTTP Client:** GET `/api/invoice` with URL-encoded decimal parameters.
- **Generic REST consumer:** parse the documented JSON fields.
- **CGS3 Community Website:** use HTTPS iframe integration or approved reverse-proxy routing.

## Important restrictions

- No visitor-controlled source code compilation / execution. Supporting arbitrary Java code requires a dedicated untrusted-code sandbox with isolated containers, no networking, CPU/memory/time quotas, request-level isolation and abuse controls.
- Invoice endpoint uses positive decimals with up to 2 fractional digits, validates maximum inputs, rejects negative values and discounts exceeding subtotal.
- Educational demo only: no database, authentication, payments, personal data or invoicing ledger.
- Add external rate limiting and monitoring before high-traffic production use. Do not claim full production security based on a compilation test.
- The Java version must be independently verified in the deployment's `/health` output; Java 27 is not verified merely by the Dockerfile.
