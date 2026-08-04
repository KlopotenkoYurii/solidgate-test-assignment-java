package com.klopotenko.solidgate.e2e;

import static org.assertj.core.api.Assertions.assertThat;

import com.codeborne.selenide.SelenideConfig;
import com.codeborne.selenide.SelenideDriver;
import com.klopotenko.solidgate.api.OrderStatusClient;
import com.klopotenko.solidgate.api.PaymentPageClient;
import com.klopotenko.solidgate.api.model.PaymentPageRequestBuilder;
import com.klopotenko.solidgate.config.SolidgateCredentials;
import com.klopotenko.solidgate.service.OrderStatusAwaiter;
import com.klopotenko.solidgate.service.PaymentFlowReporter;
import com.klopotenko.solidgate.service.SuccessfulPaymentFlow;
import com.klopotenko.solidgate.ui.model.CardDetails;
import com.klopotenko.solidgate.ui.page.PaymentPage;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SuccessfulPaymentFlowE2ETest {

    private static final long ORDER_AMOUNT = 1020;
    private static final String ORDER_CURRENCY = "USD";
    private static final CardDetails SUCCESSFUL_TEST_CARD = new CardDetails(
            "4067429974719265", "12/30", "123", "Test Customer", "test@solidgate.com");

    private SelenideDriver driver;

    @BeforeEach
    void openBrowser() {
        driver = new SelenideDriver(new SelenideConfig()
                .browser(System.getProperty("browser", "chrome"))
                .headless(Boolean.parseBoolean(System.getProperty("headless", "false")))
                .browserSize("1280x900")
                .timeout(Long.getLong("ui.timeout.ms", 60_000L))
                .reportsFolder("target/selenide-reports"));
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.close();
        }
    }

    @Test
    void completesHostedCardPaymentAndConfirmsFinalApiState() {
        var credentials = SolidgateCredentials.fromEnvironment();
        var paymentPageClient = new PaymentPageClient(credentials);
        var orderStatusClient = new OrderStatusClient(credentials);
        var request = new PaymentPageRequestBuilder()
                .amount(ORDER_AMOUNT)
                .currency(ORDER_CURRENCY)
                .description("Solidgate automated payment")
                .customerEmail(SUCCESSFUL_TEST_CARD.email())
                .publicName("Solidgate Test Store")
                .build();
        var flow = new SuccessfulPaymentFlow(
                paymentPageClient::createPaymentPage,
                (pageUrl, card) -> PaymentPage.open(driver, pageUrl)
                        .payWith(card)
                        .shouldShowSuccessfulPayment(),
                orderStatusClient::getOrderStatus,
                new OrderStatusAwaiter(
                        Duration.ofSeconds(Long.getLong("status.timeout.seconds", 90L)),
                        Duration.ofSeconds(Long.getLong("status.poll.seconds", 2L))),
                PaymentFlowReporter.console(System.out));

        var result = flow.execute(request, SUCCESSFUL_TEST_CARD);

        assertThat(result.order().orderId()).isEqualTo(request.order().orderId());
        assertThat(result.order().amount()).isEqualTo(request.order().amount());
        assertThat(result.order().currency()).isEqualTo(request.order().currency());
        assertThat(result.order().status()).isEqualTo("settle_ok");
        assertThat(result.transactions().values()).anySatisfy(transaction -> {
            assertThat(transaction.amount()).isEqualTo(request.order().amount());
            assertThat(transaction.currency()).isEqualTo(request.order().currency());
            assertThat(transaction.operation()).isEqualTo("settle");
            assertThat(transaction.status()).isEqualTo("success");
        });
    }
}
