package com.hospital.service;

import java.util.List;

import com.hospital.dao.AppointmentDAO;
import com.hospital.model.Appointment;

public class AppointmentService {
    private AppointmentDAO appointmentDAO = new AppointmentDAO();
    
    public boolean bookAppointment(Appointment appointment){
        return appointmentDAO.bookAppointment(appointment);
    }

    public Appointment getAppointmentById(int appointmentId){
        return appointmentDAO.getAppointmentById(appointmentId);
    }   

    public List<Appointment> getAllAppointments(){
        return appointmentDAO.getAllAppointments();
    }

    public List<Appointment> getAppointmentByPatientId(int patientId){
        return appointmentDAO.getAppointmentsByPatientId(patientId);
    }

    public List<Appointment> getAppointmentByDoctorId(int doctorId){
        return appointmentDAO.getAppointmentsByDoctorId(doctorId);
    }

    public boolean cancelAppointment(int appointmentId){
        return appointmentDAO.cancelAppointment(appointmentId);
    }
}
