package com.klopotenko.solidgate.ui.component;

import static com.codeborne.selenide.Condition.visible;

import com.codeborne.selenide.SelenideDriver;
import com.codeborne.selenide.SelenideElement;
import com.klopotenko.solidgate.ui.model.CardDetails;

public final class CardPaymentComponent {

    private final SelenideElement cardNumber;
    private final SelenideElement cardExpiryDate;
    private final SelenideElement cardCvv;
    private final SelenideElement cardHolder;
    private final SelenideElement email;
    private final SelenideElement termsCheckbox;
    private final SelenideElement submitButton;

    public CardPaymentComponent(SelenideDriver driver) {
        cardNumber = driver.$("[data-testid='cardNumber']").as("card number");
        cardExpiryDate = driver.$("[data-testid='cardExpiryDate']").as("card expiry date");
        cardCvv = driver.$("[data-testid='cardCvv']").as("card CVV");
        cardHolder = driver.$("[data-testid='cardHolder']").as("cardholder name");
        email = driver.$("[data-testid='charity-email']").as("customer email");
        termsCheckbox = driver.$("[data-testid='terms-checkbox']").as("terms checkbox");
        submitButton = driver.$("[data-testid='submit']").as("payment submit button");
    }

    public CardPaymentComponent shouldBeReady() {
        cardNumber.shouldBe(visible);
        submitButton.shouldBe(visible);
        return this;
    }

    public void pay(CardDetails card) {
        cardNumber.setValue(card.number());
        cardExpiryDate.setValue(card.expiry());
        cardCvv.setValue(card.cvv());
        if (cardHolder.exists()) {
            cardHolder.setValue(card.holder());
        }
        if (email.exists()) {
            email.setValue(card.email());
        }
        if (termsCheckbox.exists() && !"true".equals(termsCheckbox.getAttribute("aria-checked"))) {
            termsCheckbox.click();
        }
        submitButton.click();
    }
}
