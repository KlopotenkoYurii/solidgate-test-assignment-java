package com.klopotenko.solidgate.service;

import com.klopotenko.solidgate.api.model.OrderStatusResponse;
import com.klopotenko.solidgate.api.model.PaymentPageInitRequest;
import com.klopotenko.solidgate.api.model.PaymentPageInitResponse;
import com.klopotenko.solidgate.ui.model.CardDetails;
import java.util.Objects;
import java.util.function.Supplier;

public final class SuccessfulPaymentFlow {

    private final PaymentPageCreator paymentPageCreator;
    private final CardPaymentCheckout cardPaymentCheckout;
    private final OrderStatusProvider orderStatusProvider;
    private final OrderStatusAwaiter orderStatusAwaiter;
    private final PaymentFlowReporter reporter;

    public SuccessfulPaymentFlow(
            PaymentPageCreator paymentPageCreator,
            CardPaymentCheckout cardPaymentCheckout,
            OrderStatusProvider orderStatusProvider,
            OrderStatusAwaiter orderStatusAwaiter) {
        this(paymentPageCreator, cardPaymentCheckout, orderStatusProvider, orderStatusAwaiter,
                PaymentFlowReporter.noOp());
    }

    public SuccessfulPaymentFlow(
            PaymentPageCreator paymentPageCreator,
            CardPaymentCheckout cardPaymentCheckout,
            OrderStatusProvider orderStatusProvider,
            OrderStatusAwaiter orderStatusAwaiter,
            PaymentFlowReporter reporter) {
        this.paymentPageCreator =
                Objects.requireNonNull(paymentPageCreator, "paymentPageCreator must not be null");
        this.cardPaymentCheckout =
                Objects.requireNonNull(cardPaymentCheckout, "cardPaymentCheckout must not be null");
        this.orderStatusProvider =
                Objects.requireNonNull(orderStatusProvider, "orderStatusProvider must not be null");
        this.orderStatusAwaiter =
                Objects.requireNonNull(orderStatusAwaiter, "orderStatusAwaiter must not be null");
        this.reporter = Objects.requireNonNull(reporter, "reporter must not be null");
    }

    public OrderStatusResponse execute(PaymentPageInitRequest request, CardDetails card) {
        Objects.requireNonNull(request, "request must not be null");
        Objects.requireNonNull(request.order(), "request.order must not be null");
        Objects.requireNonNull(card, "card must not be null");

        var paymentPage = runStep(
                PaymentFlowStep.CREATE_PAYMENT_PAGE, () -> paymentPageCreator.create(request));
        runStep(PaymentFlowStep.COMPLETE_CHECKOUT, () -> {
            cardPaymentCheckout.pay(paymentPage.url(), card);
            return null;
        });

        return runStep(PaymentFlowStep.VERIFY_ORDER_STATUS, () -> orderStatusAwaiter.awaitSuccessfulOrder(
                () -> orderStatusProvider.get(request.order().orderId())));
    }

    private <T> T runStep(PaymentFlowStep step, Supplier<T> action) {
        reporter.started(step);
        try {
            T result = action.get();
            reporter.completed(step);
            return result;
        } catch (RuntimeException exception) {
            reporter.failed(step, exception);
            throw new PaymentFlowException(step, exception);
        }
    }

    @FunctionalInterface
    public interface PaymentPageCreator {
        PaymentPageInitResponse create(PaymentPageInitRequest request);
    }

    @FunctionalInterface
    public interface CardPaymentCheckout {
        void pay(String pageUrl, CardDetails card);
    }

    @FunctionalInterface
    public interface OrderStatusProvider {
        OrderStatusResponse get(String orderId);
    }
}
