package com.hospital.service;

import java.util.List;

import com.hospital.dao.PatientDAO;
import com.hospital.model.Patient;

public class PatientService {
    
    private PatientDAO patientDAO = new PatientDAO();

    public boolean addPatient(Patient patient){
        return patientDAO.addPatient(patient);
    }

    public Patient getPatientById(int patientId){
        return patientDAO.getPatientById(patientId);
    }

    public boolean updatePatient(Patient patient){
        return patientDAO.updatePatient(patient);
    }

    public boolean deletePatient(int patientId){
        return patientDAO.deletePatient(patientId);
    }   

    public List<Patient> getAllPatients(){
        return patientDAO.getAllPatients();
    }
}
