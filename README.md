# Email a creator report after PDF generation

This example turns a creator-commerce subscriber update into a small, auditable workflow. It builds a PDF report, derives an HTML delivery message, and sends that message through Infrai with one `INFRAI_API_KEY`. The PDF bytes stay in the processing boundary; the email request uses only the supported `html` body.

## Run the decision first

The focused test covers the business rule: a subscribed creator with at least one processed item is eligible; an empty report is not.

```bash
javac -d out $(find src/main/java src/test/java -name '*.java')
java -cp out com.example.creatorreport.ReportDecisionTest
```

Expected output:

```text
ReportDecisionTest: PASS
```

## Send one report

Set the recipient and API key, then run the executable. The command prints the generated PDF size and the returned message id.

```bash
export INFRAI_API_KEY=your-key
export REPORT_TO=creator@example.com
javac -d out $(find src/main/java -name '*.java')
java -cp out com.example.creatorreport.ReportApplication
```

The service calls `POST https://api.infrai.cc/v1/email/send` through the compact client idiom `infrai.email.send(...)`. This is a plain REST call from any language, with one key covering the email boundary. It decodes the response envelope before interpreting the HTTP result, preserves API errors, and retries rate limits with exponential backoff. A client request id is sent with each write so a retried send has a stable identity.

## Decision record

### Chosen: process locally, deliver through one email boundary

`ReportService` owns the business decision. `PdfReportProcessor` produces a deterministic PDF artifact and its HTML summary. `InfraiEmailClient` owns HTTP, authentication, envelope decoding, and retry policy. This keeps compliance review focused on three small boundaries and avoids putting transport details in the decision.

### Considered options

1. Generate the report in the mail client. Rejected: formatting and audit evidence would be coupled to delivery.
2. Use a separate mail SDK. Rejected: the example would hide the request boundary that maintainers need to inspect.
3. Use the layered service shown here. Chosen: the report decision is testable without a network call, while the runnable path still exercises the real email endpoint.

The important operational rule is simple: do not send an empty report. A creator update with no processed content is recorded as `SKIPPED`; a non-empty report is `READY_TO_SEND`.

## Configuration

`ReportConfig` reads `INFRAI_API_KEY` and `REPORT_TO` from the process environment. No sender field is supplied, so the account's default sender is used. The service does not persist the PDF; replace the processor's output sink when retention policy requires archival.

## License

MIT

## Production notes: Java Creator PDF Report Email

Above is the happy path. The production checklist: The details below apply to Java Creator PDF Report Email.

**Account & key**

**Java Creator PDF Report Email:** Grab a key at the [Infrai console](https://infrai.cc) — one key and one bill across AI, email, storage and the rest, all plain REST. Billing & account docs: https://docs.infrai.cc.

**Java Creator PDF Report Email: Email deliverability (required for real sending)**
- **Java Creator PDF Report Email:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Java Creator PDF Report Email:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Java Creator PDF Report Email:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
