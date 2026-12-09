
package com.hospital.dao;

import java.sql.*;
import java.sql.Date;
import java.util.*;

import com.hospital.connection.DBConnection;
import com.hospital.model.Bill;

public class BillDAO {

    // 1. Generate Bill
    public boolean generateBill(Bill bill) {

        String query = "INSERT INTO bills (appointment_id, amount, payment_status) VALUES (?, ?, ?)";

        try (
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(query)
        ) {
            pstmnt.setInt(1, bill.getAppointmentId());
            pstmnt.setBigDecimal(2, bill.getAmount());
            pstmnt.setString(3, bill.getPaymentStatus());

            int rowsAffected = pstmnt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 2. Get Bill By Appointment ID
    public Bill getBillByAppointmentId(int appointmentId) {

        String query = "SELECT * FROM bills WHERE appointment_id = ?";

        try (
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(query)
        ) {
            pstmnt.setInt(1, appointmentId);

            try (ResultSet rs = pstmnt.executeQuery()) {

                if (rs.next()) {
                    Bill bill = new Bill();

                    bill.setBillId(rs.getInt("bill_id"));
                    bill.setAppointmentId(rs.getInt("appointment_id"));
                    bill.setAmount(rs.getBigDecimal("amount"));
                    bill.setPaymentStatus(rs.getString("payment_status"));

                    Date paymentDate = rs.getDate("payment_date");

                    if (paymentDate != null) {
                        bill.setPaymentDate(paymentDate.toLocalDate());
                    }

                    bill.setGeneratedAt(
                        rs.getTimestamp("generated_at").toLocalDateTime()
                    );

                    return bill;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // 3. Get All Bills
    public List<Bill> getAllBills() {

        String query = "SELECT * FROM bills";
        List<Bill> bills = new ArrayList<>();

        try (
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(query);
            ResultSet rs = pstmnt.executeQuery()
        ) {
            while (rs.next()) {
                Bill bill = new Bill();

                bill.setBillId(rs.getInt("bill_id"));
                bill.setAppointmentId(rs.getInt("appointment_id"));
                bill.setAmount(rs.getBigDecimal("amount"));
                bill.setPaymentStatus(rs.getString("payment_status"));

                Date paymentDate = rs.getDate("payment_date");

                if (paymentDate != null) {
                    bill.setPaymentDate(paymentDate.toLocalDate());
                }

                bill.setGeneratedAt(
                    rs.getTimestamp("generated_at").toLocalDateTime()
                );

                bills.add(bill);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bills;
    }

    // 4. Update Payment Status
    public boolean updatePaymentStatus(int billId, String status) {

        if (status == null ||
            (!status.equalsIgnoreCase("PAID") &&
             !status.equalsIgnoreCase("PENDING"))) {
            return false;
        }

        String query = "UPDATE bills SET payment_status = ?, payment_date = ? WHERE bill_id = ?";

        try (
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(query)
        ) {
            pstmnt.setString(1, status);

            if (status.equalsIgnoreCase("PAID")) {
                pstmnt.setDate(
                    2, java.sql.Date.valueOf(java.time.LocalDate.now())
                );
            } else {
                pstmnt.setNull(2, Types.DATE);
            }

            pstmnt.setInt(3, billId);

            int rowsAffected = pstmnt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 5. Get Bill By ID
    public Bill getBillById(int billId) {

        String query = "SELECT * FROM bills WHERE bill_id = ?";

        try (
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(query)
        ) {
            pstmnt.setInt(1, billId);

            try (ResultSet rs = pstmnt.executeQuery()) {

                if (rs.next()) {
                    Bill bill = new Bill();

                    bill.setBillId(rs.getInt("bill_id"));
                    bill.setAppointmentId(rs.getInt("appointment_id"));
                    bill.setAmount(rs.getBigDecimal("amount"));
                    bill.setPaymentStatus(rs.getString("payment_status"));

                    Date payment = rs.getDate("payment_date");

                    if (payment != null) {
                        bill.setPaymentDate(payment.toLocalDate());
                    }

                    bill.setGeneratedAt(
                        rs.getTimestamp("generated_at").toLocalDateTime()
                    );

                    return bill;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // 6. Get Bills By Payment Status
    public List<Bill> getBillsByPaymentStatus(String status) {

        String query = "SELECT * FROM bills WHERE payment_status = ?";
        List<Bill> bills = new ArrayList<>();

        try (
            Connection connect = DBConnection.getConnection();
            PreparedStatement pstmnt = connect.prepareStatement(query)
        ) {
            pstmnt.setString(1, status);

            try (ResultSet rs = pstmnt.executeQuery()) {

                while (rs.next()) {
                    Bill bill = new Bill();

                    bill.setBillId(rs.getInt("bill_id"));
                    bill.setAppointmentId(rs.getInt("appointment_id"));
                    bill.setAmount(rs.getBigDecimal("amount"));
                    bill.setPaymentStatus(rs.getString("payment_status"));

                    Date payment = rs.getDate("payment_date");

                    if (payment != null) {
                        bill.setPaymentDate(payment.toLocalDate());
                    }

                    bill.setGeneratedAt(
                        rs.getTimestamp("generated_at").toLocalDateTime()
                    );

                    bills.add(bill);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bills;
    }
}
