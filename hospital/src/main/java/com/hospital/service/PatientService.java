
package com.hospital.service;

import java.util.List;

import com.hospital.dao.PatientDAO;
import com.hospital.model.Patient;

public class PatientService {

    private PatientDAO patientDAO = new PatientDAO();

    public boolean addPatient(Patient patient) {

        if (patient == null ||
            patient.getName() == null ||
            patient.getName().trim().isEmpty() ||
            patient.getAge() < 1 ||
            patient.getAge() > 120 ||
            patient.getPhone() == null ||
            patient.getPhone().trim().isEmpty()) {
            return false;
        }

        return patientDAO.addPatient(patient);
    }

    public Patient getPatientById(int patientId) {
        if (patientId <= 0) return null;
        return patientDAO.getPatientById(patientId);
    }

    public boolean updatePatient(Patient patient) {
        if (patient == null || patient.getPatientId() <= 0) {
            return false;
        }
        return patientDAO.updatePatient(patient);
    }

    public boolean deletePatient(int patientId) {
        if (patientId <= 0) return false;
        return patientDAO.deletePatient(patientId);
    }

    public List<Patient> getAllPatients() {
        return patientDAO.getAllPatients();
    }
}
