# Solidgate Test Assignment

Automated tests for a successful Solidgate card payment flow. The project creates a hosted payment page through the API, completes the checkout in a browser, polls the order status, and verifies the final settled transaction.

## Technology stack

- Java 21
- Maven Wrapper
- JUnit 5 and AssertJ
- REST Assured
- Jackson
- Selenide and Selenium
- Awaitility
- MockWebServer

## Test coverage

The project contains deterministic unit and integration-style tests for:

- credential validation and request signing;
- JSON serialization and response mapping;
- Payment Page and Order Status API clients;
- payment request construction;
- Order Status polling and timeout handling;
- hosted checkout Page Objects and Page Components;
- successful payment flow orchestration.

The credentialed E2E scenario covers the complete flow:

1. Build a unique payment request.
2. Create a hosted Solidgate payment page.
3. Submit the documented successful test card through the browser.
4. Wait until the order reaches `settle_ok`.
5. Verify the successful `settle` transaction amount and currency.

## Design

The code separates API, UI, orchestration, and configuration concerns:

- `api` contains focused clients, transport logic, and request/response models.
- `security` generates Solidgate request signatures.
- `json` owns JSON serialization and mapping.
- `ui/page` implements Page Objects for checkout and result pages.
- `ui/component` implements the reusable card payment Page Component.
- `service` coordinates the complete payment flow and Order Status polling.

`PaymentPage` and `PaymentResultPage` expose user-level actions and assertions instead of browser details. `CardPaymentComponent` encapsulates the checkout fields, including optional fields that may not be rendered for every payment page configuration.

API dependencies are injected into `SuccessfulPaymentFlow` through small functional interfaces. This keeps orchestration tests fast and deterministic while the E2E test composes the real API clients and Page Objects.

## Prerequisites

- JDK 21
- Google Chrome for browser tests
- internet access for the credentialed E2E scenario
- valid Solidgate test API credentials

A separate Maven installation is not required because the repository includes Maven Wrapper.

## Credentials

Provide credentials through environment variables. Never commit them to the repository.

```bash
export SOLIDGATE_PUBLIC_KEY="your-public-key"
export SOLIDGATE_SECRET_KEY="your-secret-key"
```

`SolidgateCredentials` validates both variables and redacts their values in its string representation.

## Running tests

Run the deterministic unit, API, service, and local headless browser tests:

```bash
./mvnw test
```

The regular test lifecycle excludes `*E2ETest` classes, so it does not create a real payment.

Run the complete credentialed payment scenario in headless Chrome:

```bash
./mvnw -Pe2e -Dheadless=true verify
```

Useful optional E2E properties:

```bash
./mvnw -Pe2e \
  -Dheadless=true \
  -Dbrowser=chrome \
  -Dui.timeout.ms=60000 \
  -Dstatus.timeout.seconds=90 \
  -Dstatus.poll.seconds=2 \
  verify
```

Set `-Dheadless=false` to observe the checkout in a visible browser.

## Project structure

```text
src/
├── main/java/com/klopotenko/solidgate/
│   ├── api/          API clients, transport, and models
│   ├── config/       Environment-based credentials
│   ├── json/         JSON serialization
│   ├── security/     Request signature generation
│   ├── service/      Polling and payment orchestration
│   └── ui/           Page Objects, components, and UI models
└── test/java/com/klopotenko/solidgate/
    ├── api/          API client tests with MockWebServer
    ├── e2e/          Credentialed end-to-end scenario
    ├── service/      Flow and polling tests
    └── ui/           Local browser tests for Page Objects
```

Generated Maven and Selenide reports are written under `target/`, which is excluded from version control.

## Test payment data

The E2E test uses Solidgate's documented successful test card data. It must be used only with test credentials and the test payment environment.

## References

- [Solidgate test payments](https://docs.solidgate.com/payments/testing/#success-orders)
- [Solidgate API authentication](https://api-docs.solidgate.com/#section/Authentication)
