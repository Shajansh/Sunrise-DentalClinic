package com.sunrisedental.pattern;

import java.math.BigDecimal;

/**
 * DECORATOR PATTERN used by billing.
 * A base treatment charge can be wrapped by decorators without changing the base class.
 */
public final class MedicalRecordDecorator {

    private MedicalRecordDecorator() {
    }


    public interface Charge {

        BigDecimal amount();

        String description();
    }


    public static class TreatmentCharge implements Charge {

        private final BigDecimal subtotal;


        public TreatmentCharge(BigDecimal subtotal) {
            this.subtotal = positive(subtotal);
        }


        @Override
        public BigDecimal amount() {
            return subtotal;
        }


        @Override
        public String description() {
            return "Treatment subtotal";
        }
    }


    public abstract static class ChargeDecorator implements Charge {

        protected final Charge wrapped;


        protected ChargeDecorator(Charge wrapped) {

            if (wrapped == null) {
                throw new IllegalArgumentException(
                        "Wrapped charge is required."
                );
            }

            this.wrapped = wrapped;
        }
    }


    public static class DiscountDecorator extends ChargeDecorator {

        private final BigDecimal discount;


        public DiscountDecorator(
                Charge wrapped,
                BigDecimal discount
        ) {

            super(wrapped);

            this.discount =
                    positive(discount);
        }


        @Override
        public BigDecimal amount() {

            return wrapped
                    .amount()
                    .subtract(discount)
                    .max(BigDecimal.ZERO);
        }


        @Override
        public String description() {

            return wrapped.description()
                    + " - discount";
        }
    }


    public static BigDecimal calculateFinalAmount(
            BigDecimal subtotal,
            BigDecimal discount
    ) {

        Charge charge =
                new TreatmentCharge(subtotal);


        if (discount != null
                && discount.compareTo(BigDecimal.ZERO) > 0) {

            charge =
                    new DiscountDecorator(
                            charge,
                            discount
                    );
        }


        return charge.amount();
    }


    private static BigDecimal positive(BigDecimal value) {

        return value == null
                ? BigDecimal.ZERO
                : value.max(BigDecimal.ZERO);
    }
}