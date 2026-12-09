
package com.hospital;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.hospital.service.AppointmentService;

class AppointmentServiceTest {

    AppointmentService appointmentService = new AppointmentService();

    @Test
    void testBookAppointmentWithNull() {
        assertFalse(appointmentService.bookAppointment(null));
    }

    @Test
    void testGetAppointmentWithInvalidId() {
        assertNull(appointmentService.getAppointmentById(0));
    }

    @Test
    void testGetAppointmentsByInvalidPatientId() {
        assertTrue(
            appointmentService.getAppointmentsByPatientId(0).isEmpty()
        );
    }

    @Test
    void testGetAppointmentsByInvalidDoctorId() {
        assertTrue(
            appointmentService.getAppointmentsByDoctorId(0).isEmpty()
        );
    }

    @Test
    void testCancelAppointmentWithInvalidId() {
        assertFalse(appointmentService.cancelAppointment(0));
    }
}
