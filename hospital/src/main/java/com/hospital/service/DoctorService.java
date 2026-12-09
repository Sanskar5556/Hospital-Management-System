package com.hospital.service;

import java.util.List;

import com.hospital.dao.DoctorDAO;
import com.hospital.model.Doctor;

public class DoctorService {
    
    private DoctorDAO doctorDAO = new DoctorDAO();

    public boolean addDoctor(Doctor doctor){
        return doctorDAO.addDoctor(doctor);
    }

    public Doctor getDoctorById(int doctorId){
        return doctorDAO.getDoctorById(doctorId);
    }

    public boolean updateDoctor(Doctor doctor){
        return doctorDAO.updateDoctor(doctor);
    }

    public boolean deleteDoctor(int doctorId){
        return doctorDAO.deleteDoctor(doctorId);
    }

    public List<Doctor> getAllDoctors(){
        return doctorDAO.getAllDoctors();
    }

    public List<Doctor> getDoctorsBySpecialization(String specialization){
        return doctorDAO.getDoctorsBySpecialization(specialization);
    }
}
