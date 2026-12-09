package com.hospital.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.hospital.connection.DBConnection;
import com.hospital.model.Doctor;

public class DoctorDAO {
    
    public boolean addDoctor(Doctor doctor){
        String sql = "INSERT INTO doctors (name, specialization, phone, email, consultation_fee, availability) VALUES (?, ?, ?, ?, ?, ?)";
        try(
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(sql); 
        ){
            pstmnt.setString(1,doctor.getName());
            pstmnt.setString(2, doctor.getSpecialization());
            pstmnt.setString(3,doctor.getPhone());
            pstmnt.setString(4,doctor.getEmail());
            pstmnt.setDouble(5,doctor.getConsultationFee());
            pstmnt.setString(6,doctor.getAvailability());

            int rowsAffected = pstmnt.executeUpdate();
            return rowsAffected>0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Doctor> getAllDoctors(){
        ArrayList<Doctor> doctors = new ArrayList<>();
        String sql = "SELECT * FROM doctors";

        try(
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(sql);
            ResultSet rs = pstmnt.executeQuery();
        ){
            while(rs.next()){
                Doctor doctor = new Doctor();
                doctor.setDoctorId(rs.getInt("doctor_id"));
                doctor.setName(rs.getString("name"));
                doctor.setSpecialization(rs.getString("specialization"));
                doctor.setPhone(rs.getString("phone"));
                doctor.setEmail(rs.getString("email"));
                doctor.setConsultationFee(rs.getDouble("consultation_fee"));
                doctor.setAvailability(rs.getString("availability"));
                doctors.add(doctor);
            }
        }catch (SQLException e) {
            e.printStackTrace();
        }
        return doctors;
    }

    public Doctor getDoctorById(int doctorId){
        String sql = "Select * from doctors where doctor_id = ?";

        try(
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(sql);
        ){
            pstmnt.setInt(1, doctorId);
            ResultSet rs = pstmnt.executeQuery();
            if(rs.next()){
                Doctor doctor = new Doctor();
                doctor.setDoctorId(rs.getInt("doctor_id"));
                doctor.setName(rs.getString("name"));
                doctor.setSpecialization(rs.getString("specialization"));
                doctor.setPhone(rs.getString("phone"));
                doctor.setEmail(rs.getString("email"));
                doctor.setConsultationFee(rs.getDouble("consultation_fee"));
                doctor.setAvailability(rs.getString("availability"));
                return doctor;
            }
        }catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateDoctor(Doctor doctor){
        String sql = "UPDATE doctors SET name = ?, specialization = ?, phone = ?, email = ?, consultation_fee = ?, availability = ? WHERE doctor_id = ?";
        try(
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(sql);
        ){
            pstmnt.setString(1,doctor.getName());
            pstmnt.setString(2,doctor.getSpecialization());
            pstmnt.setString(3,doctor.getPhone());
            pstmnt.setString(4,doctor.getEmail());
            pstmnt.setDouble(5, doctor.getConsultationFee());
            pstmnt.setString(6,doctor.getAvailability());
            pstmnt.setInt(7,doctor.getDoctorId());

            int rowsAffected = pstmnt.executeUpdate();

            return rowsAffected>0;
        }catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteDoctor(int doctorId){
        String sql = "DELETE from doctors where doctor_id = ?";
        try(
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(sql);
        ){
            pstmnt.setInt(1,doctorId);
            int rowsAffected = pstmnt.executeUpdate();
            return rowsAffected>0;
        }catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Doctor> getDoctorsBySpecialization(String specialization){
        String query = "Select * from doctors where specialization = ?";

        try(
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(query);
            ResultSet rs = pstmnt.executeQuery();
        ){
            pstmnt.setString(1,specialization);
            List<Doctor> doctors = new ArrayList<>();
            while(rs.next()){
                Doctor doctor = new Doctor();
                doctor.setDoctorId(rs.getInt("doctor_id"));
                doctor.setName(rs.getString("name"));
                doctor.setSpecialization(rs.getString("specialization"));
                doctor.setPhone(rs.getString("phone"));
                doctor.setEmail(rs.getString("email"));
                doctor.setConsultationFee(rs.getDouble("consultation_fee"));
                doctor.setAvailability(rs.getString("availability"));
                doctors.add(doctor);
            }
            return doctors;
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }

    }

}
