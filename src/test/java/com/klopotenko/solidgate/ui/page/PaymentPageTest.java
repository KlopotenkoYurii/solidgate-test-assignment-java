package com.klopotenko.solidgate.ui.page;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.codeborne.selenide.SelenideConfig;
import com.codeborne.selenide.SelenideDriver;
import com.klopotenko.solidgate.ui.model.CardDetails;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PaymentPageTest {

    private static final CardDetails TEST_CARD = new CardDetails(
            "4067429974719265", "12/30", "123", "Test Customer", "test@solidgate.com");

    @TempDir
    Path tempDirectory;

    private final SelenideDriver driver = new SelenideDriver(new SelenideConfig()
            .headless(true)
            .browserSize("1280x900")
            .reportsFolder("target/selenide-reports"));

    @AfterEach
    void closeBrowser() {
        driver.close();
    }

    @Test
    void fillsAndSubmitsCardPayment() throws IOException {
        Path fixture = writePaymentFormFixture("false");

        PaymentPage.open(driver, fixture.toUri().toString()).payWith(TEST_CARD);

        assertThat(driver.$("[data-testid='cardNumber']").getValue()).isEqualTo(TEST_CARD.number());
        assertThat(driver.$("[data-testid='cardExpiryDate']").getValue()).isEqualTo(TEST_CARD.expiry());
        assertThat(driver.$("[data-testid='cardCvv']").getValue()).isEqualTo(TEST_CARD.cvv());
        assertThat(driver.$("[data-testid='cardHolder']").getValue()).isEqualTo(TEST_CARD.holder());
        assertThat(driver.$("[data-testid='charity-email']").getValue()).isEqualTo(TEST_CARD.email());
        assertThat(driver.$("[data-testid='terms-checkbox']").getAttribute("aria-checked"))
                .isEqualTo("true");
        assertThat(driver.$("body").getAttribute("data-submitted")).isEqualTo("true");
    }

    @Test
    void keepsAlreadyAcceptedTermsSelected() throws IOException {
        Path fixture = writePaymentFormFixture("true");

        PaymentPage.open(driver, fixture.toUri().toString()).payWith(TEST_CARD);

        assertThat(driver.$("[data-testid='terms-checkbox']").getAttribute("aria-checked"))
                .isEqualTo("true");
    }

    @Test
    void submitsWhenTermsCheckboxIsNotConfigured() throws IOException {
        Path fixture = writePaymentFormFixture(null);

        PaymentPage.open(driver, fixture.toUri().toString()).payWith(TEST_CARD);

        assertThat(driver.$("body").getAttribute("data-submitted")).isEqualTo("true");
    }

    @Test
    void submitsWhenOnlyRequiredCardFieldsAreConfigured() throws IOException {
        Path fixture = writeMinimalPaymentFormFixture();

        PaymentPage.open(driver, fixture.toUri().toString()).payWith(TEST_CARD);

        assertThat(driver.$("[data-testid='cardNumber']").getValue()).isEqualTo(TEST_CARD.number());
        assertThat(driver.$("[data-testid='cardExpiryDate']").getValue()).isEqualTo(TEST_CARD.expiry());
        assertThat(driver.$("[data-testid='cardCvv']").getValue()).isEqualTo(TEST_CARD.cvv());
        assertThat(driver.$("body").getAttribute("data-submitted")).isEqualTo("true");
    }

    @Test
    void recognizesSuccessfulPaymentResult() throws IOException {
        Path fixture = tempDirectory.resolve("successful-payment.html");
        Files.writeString(fixture, """
                <!doctype html>
                <html lang="en">
                  <body>
                    <main>
                      <div data-testid="status-title">Payment successful!</div>
                    </main>
                  </body>
                </html>
                """);
        driver.open(fixture.toUri().toString());

        new PaymentResultPage(driver).shouldShowSuccessfulPayment();
    }

    @Test
    void continuesToPaymentResultAfterSubmitting() throws IOException {
        Path fixture = writePaymentFormFixture(
                null, "document.body.innerHTML = '<h1>The payment was successful</h1>'");

        PaymentPage.open(driver, fixture.toUri().toString())
                .payWith(TEST_CARD)
                .shouldShowSuccessfulPayment();
    }

    @Test
    void explainsVisibleCheckoutValidationErrorsWithoutWaitingForSuccessPage() throws IOException {
        Path fixture = tempDirectory.resolve("invalid-payment-page.html");
        Files.writeString(fixture, """
                <!doctype html>
                <html lang="en">
                  <body>
                    <div data-testid="cardNumber-field" data-errored="true">
                      <label data-testid="cardNumber-label">Card number</label>
                      <span id="cardNumber_error-text">Check card number</span>
                    </div>
                    <div data-testid="cardExpiryDate-field" data-errored="true">
                      <label data-testid="cardExpiryDate-label">Card expiry</label>
                      <span id="cardExpiryDate_error-text">Enter a valid expiry date</span>
                    </div>
                    <div data-testid="cardCvv-field" data-errored="true">
                      <label data-testid="cardCvv-label">CVC</label>
                      <span id="cardCvv_error-text">Enter a valid security code</span>
                    </div>
                  </body>
                </html>
                """);
        driver.open(fixture.toUri().toString());

        assertThatThrownBy(() -> new PaymentResultPage(driver).shouldShowSuccessfulPayment())
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Card number: Check card number")
                .hasMessageContaining("Card expiry: Enter a valid expiry date")
                .hasMessageContaining("CVC: Enter a valid security code")
                .hasMessageNotContaining("Payment success message was not displayed");
    }

    private Path writePaymentFormFixture(String termsChecked) throws IOException {
        return writePaymentFormFixture(
                termsChecked, "document.body.setAttribute('data-submitted', 'true')");
    }

    private Path writePaymentFormFixture(String termsChecked, String submitAction) throws IOException {
        Path fixture = tempDirectory.resolve("payment-page.html");
        String termsCheckbox = termsChecked == null
                ? ""
                : """
                  <div data-testid="terms-checkbox" role="checkbox" aria-checked="%s"
                       style="width: 20px; height: 20px"
                       onclick="this.setAttribute('aria-checked', this.getAttribute('aria-checked') !== 'true')">
                  </div>
                  """.formatted(termsChecked);
        Files.writeString(fixture, """
                <!doctype html>
                <html lang="en">
                  <body data-submitted="false">
                    <input data-testid="cardNumber">
                    <input data-testid="cardExpiryDate">
                    <input data-testid="cardCvv">
                    <input data-testid="cardHolder">
                    <input data-testid="charity-email">
                    %s
                    <button data-testid="submit" type="button"
                            onclick="%s">Pay</button>
                  </body>
                </html>
                """.formatted(termsCheckbox, submitAction));
        return fixture;
    }

    private Path writeMinimalPaymentFormFixture() throws IOException {
        Path fixture = tempDirectory.resolve("minimal-payment-page.html");
        Files.writeString(fixture, """
                <!doctype html>
                <html lang="en">
                  <body data-submitted="false">
                    <input data-testid="cardNumber">
                    <input data-testid="cardExpiryDate">
                    <input data-testid="cardCvv">
                    <button data-testid="submit" type="button"
                            onclick="document.body.setAttribute('data-submitted', 'true')">Pay</button>
                  </body>
                </html>
                """);
        return fixture;
    }
}
