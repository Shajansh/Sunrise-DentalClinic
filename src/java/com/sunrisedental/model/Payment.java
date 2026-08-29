package com.sunrisedental.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment {

    private int paymentId;
    private int billId;
    private int cashierId;
    private BigDecimal amount;
    private String paymentMethod;
    private String referenceNumber;
    private LocalDateTime paymentDate;
    private String notes;
    private Bill bill;


    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int v) {
        paymentId = v;
    }


    public int getBillId() {
        return billId;
    }

    public void setBillId(int v) {
        billId = v;
    }


    public int getCashierId() {
        return cashierId;
    }

    public void setCashierId(int v) {
        cashierId = v;
    }


    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal v) {
        amount = v;
    }


    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String v) {
        paymentMethod = v;
    }


    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String v) {
        referenceNumber = v;
    }


    public String getPaymentReference() {
        return referenceNumber;
    }

    public void setPaymentReference(String v) {
        referenceNumber = v;
    }


    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime v) {
        paymentDate = v;
    }


    public String getNotes() {
        return notes;
    }

    public void setNotes(String v) {
        notes = v;
    }


    public Bill getBill() {
        return bill;
    }

    public void setBill(Bill v) {
        bill = v;
    }
}