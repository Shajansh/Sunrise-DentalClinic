/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sunrisedental.test;

import com.sunrisedental.model.Payment;
import com.sunrisedental.service.PaymentService;

import java.math.BigDecimal;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertFalse;

public class PaymentServiceTest {

    private PaymentService.PaymentServiceImpl service;

    @Before
    public void setUp() {
        service = new PaymentService.PaymentServiceImpl();
    }

    @Test
    public void testNullPaymentIsRejected() throws Exception {

        boolean result = service.save(null);

        assertFalse(result);
    }

    @Test
    public void testInvalidBillIdIsRejected() throws Exception {

        Payment payment = new Payment();

        payment.setBillId(0);
        payment.setAmount(new BigDecimal("1000"));
        payment.setPaymentMethod("CASH");
        payment.setCashierId(1);

        boolean result = service.save(payment);

        assertFalse(result);
    }

    @Test
    public void testZeroPaymentAmountIsRejected() throws Exception {

        Payment payment = new Payment();

        payment.setBillId(1);
        payment.setAmount(BigDecimal.ZERO);
        payment.setPaymentMethod("CASH");
        payment.setCashierId(1);

        boolean result = service.save(payment);

        assertFalse(result);
    }

    @Test
    public void testNegativePaymentAmountIsRejected() throws Exception {

        Payment payment = new Payment();

        payment.setBillId(1);
        payment.setAmount(new BigDecimal("-500"));
        payment.setPaymentMethod("CASH");
        payment.setCashierId(1);

        boolean result = service.save(payment);

        assertFalse(result);
    }

    @Test
    public void testMissingPaymentMethodIsRejected() throws Exception {

        Payment payment = new Payment();

        payment.setBillId(1);
        payment.setAmount(new BigDecimal("1000"));
        payment.setPaymentMethod("");
        payment.setCashierId(1);

        boolean result = service.save(payment);

        assertFalse(result);
    }

    @Test
    public void testInvalidCashierIsRejected() throws Exception {

        Payment payment = new Payment();

        payment.setBillId(1);
        payment.setAmount(new BigDecimal("1000"));
        payment.setPaymentMethod("CASH");
        payment.setCashierId(0);

        boolean result = service.save(payment);

        assertFalse(result);
    }
}