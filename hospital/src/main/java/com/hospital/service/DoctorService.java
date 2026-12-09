
package com.hospital.service;

import java.util.List;

import com.hospital.dao.DoctorDAO;
import com.hospital.model.Doctor;

public class DoctorService {

    private DoctorDAO doctorDAO = new DoctorDAO();

    public boolean addDoctor(Doctor doctor) {

        if (doctor == null ||
            doctor.getName() == null ||
            doctor.getName().trim().isEmpty() ||
            doctor.getSpecialization() == null ||
            doctor.getSpecialization().trim().isEmpty() ||
            doctor.getPhone() == null ||
            doctor.getPhone().trim().isEmpty() ||
            doctor.getConsultationFee() < 0) {
            return false;
        }

        return doctorDAO.addDoctor(doctor);
    }

    public Doctor getDoctorById(int doctorId) {
        if (doctorId <= 0) return null;
        return doctorDAO.getDoctorById(doctorId);
    }

    public boolean updateDoctor(Doctor doctor) {
        if (doctor == null || doctor.getDoctorId() <= 0) {
            return false;
        }
        return doctorDAO.updateDoctor(doctor);
    }

    public boolean deleteDoctor(int doctorId) {
        if (doctorId <= 0) return false;
        return doctorDAO.deleteDoctor(doctorId);
    }

    public List<Doctor> getAllDoctors() {
        return doctorDAO.getAllDoctors();
    }

    public List<Doctor> getDoctorsBySpecialization(String specialization) {
        if (specialization == null || specialization.trim().isEmpty()) {
            return List.of();
        }
        return doctorDAO.getDoctorsBySpecialization(specialization);
    }
}
