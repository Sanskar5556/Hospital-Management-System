package com.hospital.dao;

import java.sql.*;
import java.util.*;

import com.hospital.connection.DBConnection;
import com.hospital.model.Patient;

public class PatientDAO {

    public boolean addPatient(Patient patient) {

        String sql = "INSERT INTO patients (name, age, gender, phone, email, address) VALUES (?, ?, ?, ?, ?, ?)";

        try{
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(sql);

            pstmnt.setString(1, patient.getName());
            pstmnt.setInt(2, patient.getAge());
            pstmnt.setString(3, patient.getGender());
            pstmnt.setString(4, patient.getPhone());
            pstmnt.setString(5, patient.getEmail());
            pstmnt.setString(6, patient.getAddress());

            int rows = pstmnt.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Patient> getAllPatients(){
        String sql = "Select * from patients";
        
        List<Patient> patients = new ArrayList<>();

        try{
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(sql);
            ResultSet rs = pstmnt.executeQuery();
            while(rs.next()){
                Patient patient = new Patient();
                patient.setPatientId(rs.getInt("patient_id"));
                patient.setName(rs.getString("name"));
                patient.setAge(rs.getInt("age"));
                patient.setGender(rs.getString("gender"));
                patient.setPhone(rs.getString("phone"));
                patient.setEmail(rs.getString("email"));
                patient.setAddress(rs.getString("address"));
                
                patients.add(patient);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return  patients;
    }

    public Patient getPatientById(int patientId){
        try{
            Connection connect = DBConnection.getConnection();
            String sql = "Select * from patients where patient_id = ?";
            PreparedStatement pstmnt = connect.prepareStatement(sql);
            pstmnt.setInt(1, patientId);
            ResultSet rs = pstmnt.executeQuery();
            if(rs.next()){
                Patient patient = new Patient();
                patient.setPatientId(rs.getInt("patient_id"));
                patient.setName(rs.getString("name"));
                patient.setAge(rs.getInt("age"));
                patient.setGender(rs.getString("gender"));
                patient.setPhone(rs.getString("phone"));
                patient.setEmail(rs.getString("email"));
                patient.setAddress(rs.getString("address"));

                return patient;
            }
        }catch (SQLException e){
            e.printStackTrace();
        }

        return null;
    }

    public boolean updatePatient(Patient patient){
        String update = "UPDATE patients SET name = ?, age = ?, gender = ?, phone = ?, email = ?, address = ? WHERE patient_id = ?";
        try{
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(update);
            pstmnt.setString(1,patient.getName());
            pstmnt.setInt(2,patient.getAge());
            pstmnt.setString(3,patient.getGender());
            pstmnt.setString(4,patient.getPhone());
            pstmnt.setString(5,patient.getEmail());
            pstmnt.setString(6,patient.getAddress());
            pstmnt.setInt(7,patient.getPatientId());
            
            int rowsAffected = pstmnt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deletePatient(int patientId){
        try{
            Connection connect = DBConnection.getConnection();
            String delete = "Delete from patients where patient_id = ?";
            PreparedStatement pstmnt = connect.prepareStatement(delete);
            pstmnt.setInt(1, patientId);
            int rowsAffected = pstmnt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
