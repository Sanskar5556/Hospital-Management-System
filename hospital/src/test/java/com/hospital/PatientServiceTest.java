
package com.hospital;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.hospital.service.PatientService;

class PatientServiceTest {

    PatientService patientService = new PatientService();

    @Test
    void testAddPatientWithNull() {
        assertFalse(patientService.addPatient(null));
    }

    @Test
    void testGetPatientWithInvalidId() {
        assertNull(patientService.getPatientById(0));
    }

    @Test
    void testUpdatePatientWithNull() {
        assertFalse(patientService.updatePatient(null));
    }

    @Test
    void testDeletePatientWithInvalidId() {
        assertFalse(patientService.deletePatient(0));
    }
}
