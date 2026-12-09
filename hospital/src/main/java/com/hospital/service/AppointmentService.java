
package com.hospital.service;

import java.time.LocalDateTime;
import java.util.List;

import com.hospital.dao.AppointmentDAO;
import com.hospital.dao.PatientDAO;
import com.hospital.dao.DoctorDAO;
import com.hospital.model.Appointment;

public class AppointmentService {

    private AppointmentDAO appointmentDAO = new AppointmentDAO();
    private PatientDAO patientDAO = new PatientDAO();
    private DoctorDAO doctorDAO = new DoctorDAO();

    public boolean bookAppointment(Appointment appointment) {

        if (appointment == null ||
            appointment.getPatientId() <= 0 ||
            appointment.getDoctorId() <= 0 ||
            appointment.getAppointmentDateTime() == null ||
            appointment.getReason() == null ||
            appointment.getReason().trim().isEmpty()) {
            return false;
        }

        if (patientDAO.getPatientById(appointment.getPatientId()) == null) {
            return false;
        }

        if (doctorDAO.getDoctorById(appointment.getDoctorId()) == null) {
            return false;
        }

        if (!appointment.getAppointmentDateTime().isAfter(LocalDateTime.now())) {
            return false;
        }

        return appointmentDAO.bookAppointment(appointment);
    }

    public Appointment getAppointmentById(int appointmentId) {
        if (appointmentId <= 0) return null;
        return appointmentDAO.getAppointmentById(appointmentId);
    }

    public List<Appointment> getAllAppointments() {
        return appointmentDAO.getAllAppointments();
    }

    public List<Appointment> getAppointmentsByPatientId(int patientId) {
        if (patientId <= 0) return List.of();
        return appointmentDAO.getAppointmentsByPatientId(patientId);
    }

    public List<Appointment> getAppointmentsByDoctorId(int doctorId) {
        if (doctorId <= 0) return List.of();
        return appointmentDAO.getAppointmentsByDoctorId(doctorId);
    }

    public boolean cancelAppointment(int appointmentId) {
        if (appointmentId <= 0) return false;
        return appointmentDAO.cancelAppointment(appointmentId);
    }

    public boolean updateAppointmentStatus(int id, String status) {

        if (id <= 0 || status == null) {
            return false;
        }

        status = status.trim().toUpperCase();

        if (!List.of("COMPLETED", "CANCELLED").contains(status)) {
            return false;
        }

        Appointment appointment = appointmentDAO.getAppointmentById(id);

        if (appointment == null ||
            !"SCHEDULED".equalsIgnoreCase(appointment.getStatus())) {
            return false;
        }

        return appointmentDAO.updateAppointmentStatus(id, status);
    }
}
