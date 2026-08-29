/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sunrisedental.test;

import com.sunrisedental.service.AppointmentRequestService;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertFalse;

public class AppointmentRequestServiceTest {

    private AppointmentRequestService service;

    @Before
    public void setUp() {
        service = new AppointmentRequestService();
    }

    // ---------------------------------------------------------
    // PAST DATE VALIDATION
    // ---------------------------------------------------------

    @Test
    public void testPastAppointmentDateIsRejected()
            throws Exception {

        boolean result =
                service.isSchedulableSlot(
                        1,
                        LocalDate.now().minusDays(1),
                        LocalTime.of(10, 0)
                );

        assertFalse(result);
    }

    // ---------------------------------------------------------
    // BEFORE CLINIC OPENING
    // ---------------------------------------------------------

    @Test
    public void testTimeBeforeClinicOpeningIsRejected()
            throws Exception {

        boolean result =
                service.isSchedulableSlot(
                        1,
                        LocalDate.now().plusDays(1),
                        LocalTime.of(8, 30)
                );

        assertFalse(result);
    }

    // ---------------------------------------------------------
    // CLINIC BREAK
    // ---------------------------------------------------------

    @Test
    public void testClinicBreakTimeIsRejected()
            throws Exception {

        boolean result =
                service.isSchedulableSlot(
                        1,
                        LocalDate.now().plusDays(1),
                        LocalTime.of(13, 30)
                );

        assertFalse(result);
    }

    // ---------------------------------------------------------
    // INVALID 30-MINUTE SLOT
    // ---------------------------------------------------------

    @Test
    public void testInvalidTimeSlotIsRejected()
            throws Exception {

        boolean result =
                service.isSchedulableSlot(
                        1,
                        LocalDate.now().plusDays(1),
                        LocalTime.of(10, 15)
                );

        assertFalse(result);
    }

    // ---------------------------------------------------------
    // CLOSING TIME
    // ---------------------------------------------------------

    @Test
    public void testClinicClosingTimeIsRejected()
            throws Exception {

        boolean result =
                service.isSchedulableSlot(
                        1,
                        LocalDate.now().plusDays(1),
                        LocalTime.of(17, 0)
                );

        assertFalse(result);
    }

    // ---------------------------------------------------------
    // NULL REQUEST VALIDATION
    // ---------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testNullAppointmentRequestIsRejected()
            throws Exception {

        service.submit(null);
    }
}