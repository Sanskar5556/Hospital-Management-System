
package com.hospital;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.hospital.service.DoctorService;

class DoctorServiceTest {

    DoctorService doctorService = new DoctorService();

    @Test
    void testAddDoctorWithNull() {
        assertFalse(doctorService.addDoctor(null));
    }

    @Test
    void testGetDoctorWithInvalidId() {
        assertNull(doctorService.getDoctorById(0));
    }

    @Test
    void testUpdateDoctorWithNull() {
        assertFalse(doctorService.updateDoctor(null));
    }

    @Test
    void testDeleteDoctorWithInvalidId() {
        assertFalse(doctorService.deleteDoctor(0));
    }

    @Test
    void testGetDoctorsWithEmptySpecialization() {
        assertTrue(doctorService.getDoctorsBySpecialization("").isEmpty());
    }
}
