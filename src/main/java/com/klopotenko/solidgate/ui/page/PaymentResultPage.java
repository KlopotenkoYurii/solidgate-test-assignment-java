package com.klopotenko.solidgate.ui.page;

import static com.codeborne.selenide.Condition.matchText;
import static com.codeborne.selenide.Condition.visible;

import com.codeborne.selenide.SelenideDriver;
import com.codeborne.selenide.SelenideElement;

public final class PaymentResultPage {

    private static final String SUCCESSFUL_PAYMENT_TEXT =
            "(?i)payment (?:was )?(?:successful|approved)";

    private final SelenideElement statusTitle;

    public PaymentResultPage(SelenideDriver driver) {
        statusTitle = driver.$("[data-testid='status-title'], h1, h2, h3")
                .as("payment status title");
    }

    public PaymentResultPage shouldShowSuccessfulPayment() {
        statusTitle.shouldBe(visible).shouldHave(matchText(SUCCESSFUL_PAYMENT_TEXT));
        return this;
    }
}
