package com.sunrisedental.test;

import com.sunrisedental.pattern.MedicalRecordDecorator;
import java.math.BigDecimal;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class BillingCalculationTest {

    @Test
    public void testDiscountCalculation() {

        BigDecimal result =
                MedicalRecordDecorator.calculateFinalAmount(
                        new BigDecimal("5000"),
                        new BigDecimal("500")
                );

        assertEquals(
                new BigDecimal("4500"),
                result
        );
    }

    @Test
    public void testDiscountCannotMakeTotalNegative() {

        BigDecimal result =
                MedicalRecordDecorator.calculateFinalAmount(
                        new BigDecimal("1000"),
                        new BigDecimal("1500")
                );

        assertEquals(
                BigDecimal.ZERO,
                result
        );
    }
}