
package com.hospital.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.hospital.connection.DBConnection;
import com.hospital.model.Appointment;

public class AppointmentDAO {

    // 1. Book Appointment
    public boolean bookAppointment(Appointment appointment) {

        String query = "INSERT INTO appointments (patient_id, doctor_id, appointment_datetime, reason, status) VALUES (?, ?, ?, ?, ?)";

        try (
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(query)
        ) {
            pstmnt.setInt(1, appointment.getPatientId());
            pstmnt.setInt(2, appointment.getDoctorId());
            pstmnt.setTimestamp(3, Timestamp.valueOf(appointment.getAppointmentDateTime()));
            pstmnt.setString(4, appointment.getReason());
            pstmnt.setString(5, appointment.getStatus());

            int rowsAffected = pstmnt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 2. Get All Appointments
    public List<Appointment> getAllAppointments() {

        String query = "SELECT * FROM appointments";
        List<Appointment> appointments = new ArrayList<>();

        try (
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(query);
            ResultSet rs = pstmnt.executeQuery()
        ) {
            while (rs.next()) {
                Appointment appointment = new Appointment();

                appointment.setAppointmentId(rs.getInt("appointment_id"));
                appointment.setPatientId(rs.getInt("patient_id"));
                appointment.setDoctorId(rs.getInt("doctor_id"));
                appointment.setAppointmentDateTime(
                    rs.getTimestamp("appointment_datetime").toLocalDateTime()
                );
                appointment.setReason(rs.getString("reason"));
                appointment.setStatus(rs.getString("status"));

                appointments.add(appointment);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return appointments;
    }

    // 3. Get Appointment By ID
    public Appointment getAppointmentById(int appointmentId) {

        String query = "SELECT * FROM appointments WHERE appointment_id = ?";

        try (
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(query)
        ) {
            pstmnt.setInt(1, appointmentId);

            try (ResultSet rs = pstmnt.executeQuery()) {

                if (rs.next()) {
                    Appointment appointment = new Appointment();

                    appointment.setAppointmentId(rs.getInt("appointment_id"));
                    appointment.setPatientId(rs.getInt("patient_id"));
                    appointment.setDoctorId(rs.getInt("doctor_id"));
                    appointment.setAppointmentDateTime(
                        rs.getTimestamp("appointment_datetime").toLocalDateTime()
                    );
                    appointment.setReason(rs.getString("reason"));
                    appointment.setStatus(rs.getString("status"));

                    return appointment;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // 4. Get Appointments By Patient ID
    public List<Appointment> getAppointmentsByPatientId(int patientId) {

        String query = "SELECT * FROM appointments WHERE patient_id = ?";
        List<Appointment> appointments = new ArrayList<>();

        try (
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(query)
        ) {
            pstmnt.setInt(1, patientId);

            try (ResultSet rs = pstmnt.executeQuery()) {

                while (rs.next()) {
                    Appointment appointment = new Appointment();

                    appointment.setAppointmentId(rs.getInt("appointment_id"));
                    appointment.setPatientId(rs.getInt("patient_id"));
                    appointment.setDoctorId(rs.getInt("doctor_id"));
                    appointment.setAppointmentDateTime(
                        rs.getTimestamp("appointment_datetime").toLocalDateTime()
                    );
                    appointment.setReason(rs.getString("reason"));
                    appointment.setStatus(rs.getString("status"));

                    appointments.add(appointment);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return appointments;
    }

    // 5. Get Appointments By Doctor ID
    public List<Appointment> getAppointmentsByDoctorId(int doctorId) {

        String query = "SELECT * FROM appointments WHERE doctor_id = ?";
        List<Appointment> appointments = new ArrayList<>();

        try (
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(query)
        ) {
            pstmnt.setInt(1, doctorId);

            try (ResultSet rs = pstmnt.executeQuery()) {

                while (rs.next()) {
                    Appointment appointment = new Appointment();

                    appointment.setAppointmentId(rs.getInt("appointment_id"));
                    appointment.setPatientId(rs.getInt("patient_id"));
                    appointment.setDoctorId(rs.getInt("doctor_id"));
                    appointment.setAppointmentDateTime(
                        rs.getTimestamp("appointment_datetime").toLocalDateTime()
                    );
                    appointment.setReason(rs.getString("reason"));
                    appointment.setStatus(rs.getString("status"));

                    appointments.add(appointment);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return appointments;
    }

    // 6. Cancel Appointment
    public boolean cancelAppointment(int appointmentId) {

        String query = "UPDATE appointments SET status = 'CANCELLED' WHERE appointment_id = ?";

        try (
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(query)
        ) {
            pstmnt.setInt(1, appointmentId);

            int rowsAffected = pstmnt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateAppointmentStatus(int id, String status) {

        String query = "UPDATE appointments SET status = ? WHERE appointment_id = ? AND status = 'SCHEDULED'";

        try (
            Connection connect = DBConnection.getConnection();
            PreparedStatement ps = connect.prepareStatement(query)
        ) {

            ps.setString(1, status);
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
