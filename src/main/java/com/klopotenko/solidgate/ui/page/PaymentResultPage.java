package com.klopotenko.solidgate.ui.page;

import com.codeborne.selenide.SelenideDriver;
import java.time.Duration;
import java.util.stream.Collectors;
import java.util.regex.Pattern;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.TimeoutException;

public final class PaymentResultPage {

    private static final String STATUS_TITLE_SELECTOR = "[data-testid='status-title'], h1, h2, h3";
    private static final String INVALID_FIELD_SELECTOR = "[data-testid$='-field'][data-errored='true']";
    private static final Pattern SUCCESSFUL_PAYMENT_TEXT =
            Pattern.compile("payment (?:was )?(?:successful|approved)", Pattern.CASE_INSENSITIVE);
    private static final Duration RESULT_TIMEOUT = Duration.ofSeconds(60);

    private final SelenideDriver driver;

    public PaymentResultPage(SelenideDriver driver) {
        this.driver = driver;
    }

    public PaymentResultPage shouldShowSuccessfulPayment() {
        try {
            new WebDriverWait(driver.getWebDriver(), RESULT_TIMEOUT).until(webDriver -> {
                var validationErrors = validationErrors(webDriver.findElements(By.cssSelector(INVALID_FIELD_SELECTOR)));
                if (!validationErrors.isBlank()) {
                    throw new PaymentCheckoutException("Checkout validation failed: " + validationErrors);
                }
                return webDriver.findElements(By.cssSelector(STATUS_TITLE_SELECTOR)).stream()
                        .anyMatch(element -> element.isDisplayed()
                                && SUCCESSFUL_PAYMENT_TEXT.matcher(element.getText()).find());
            });
        } catch (TimeoutException exception) {
            throw new PaymentCheckoutException(
                    "Payment success message was not displayed within 60 seconds", exception);
        }
        return this;
    }

    private static String validationErrors(Iterable<WebElement> invalidFields) {
        var errors = new StringBuilder();
        for (WebElement field : invalidFields) {
            var message = field.findElements(By.cssSelector("[id$='_error-text']")).stream()
                    .map(WebElement::getText)
                    .filter(text -> !text.isBlank())
                    .collect(Collectors.joining(", "));
            if (message.isBlank()) {
                continue;
            }
            if (!errors.isEmpty()) {
                errors.append("; ");
            }
            errors.append(fieldName(field.getAttribute("data-testid"))).append(": ").append(message);
        }
        return errors.toString();
    }

    private static String fieldName(String testId) {
        return switch (testId) {
            case "cardNumber-field" -> "Card number";
            case "cardExpiryDate-field" -> "Card expiry";
            case "cardCvv-field" -> "CVC";
            default -> testId == null ? "Payment field" : testId.replace("-field", "");
        };
    }
}
