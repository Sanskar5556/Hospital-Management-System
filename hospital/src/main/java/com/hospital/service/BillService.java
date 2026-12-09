package com.hospital.service;

import java.util.List;

import com.hospital.dao.BillDAO;
import com.hospital.model.Bill;

public class BillService {
    private BillDAO billDAO = new BillDAO();

    public boolean generateBill(Bill bill) {
        return billDAO.generateBill(bill);
    }

    public Bill getBillByAppointmentId(int appointmentId) {
        return billDAO.getBillByAppointmentId(appointmentId);
    }

    public boolean updatePaymentStatus(int billId, String paymentStatus) {
        return billDAO.updatePaymentStatus(billId, paymentStatus);
    }

    public List<Bill> getAllBills() {
        return billDAO.getAllBills();
    }

    public List<Bill> getBillsByPaymentStatus(String paymentStatus) {
        return billDAO.getBillsByPaymentStatus(paymentStatus);
    }

    public Bill getBillById(int billId) {
        return billDAO.getBillById(billId);
    }
}
