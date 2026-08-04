package com.klopotenko.solidgate.ui.page;

import com.codeborne.selenide.SelenideDriver;
import com.klopotenko.solidgate.ui.component.CardPaymentComponent;
import com.klopotenko.solidgate.ui.model.CardDetails;

public final class PaymentPage {

    private final SelenideDriver driver;
    private final CardPaymentComponent cardPayment;

    private PaymentPage(SelenideDriver driver) {
        this.driver = driver;
        cardPayment = new CardPaymentComponent(driver);
    }

    public static PaymentPage open(SelenideDriver driver, String url) {
        driver.open(url);
        PaymentPage paymentPage = new PaymentPage(driver);
        paymentPage.cardPayment.shouldBeReady();
        return paymentPage;
    }

    public PaymentResultPage payWith(CardDetails card) {
        cardPayment.pay(card);
        return new PaymentResultPage(driver);
    }
}
