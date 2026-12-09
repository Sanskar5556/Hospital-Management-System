
package com.hospital.service;

import java.util.List;

import com.hospital.dao.BillDAO;
import com.hospital.dao.AppointmentDAO;
import com.hospital.model.Bill;

public class BillService {

    private BillDAO billDAO = new BillDAO();
    private AppointmentDAO appointmentDAO = new AppointmentDAO();

    public boolean generateBill(Bill bill) {

        if (bill == null ||
            bill.getAppointmentId() <= 0 ||
            bill.getAmount() == null ||
            bill.getAmount().signum() < 0) {
            return false;
        }

        if (appointmentDAO.getAppointmentById(bill.getAppointmentId()) == null) {
            return false;
        }

        if (billDAO.getBillByAppointmentId(bill.getAppointmentId()) != null) {
            return false;
        }

        return billDAO.generateBill(bill);
    }

    public Bill getBillByAppointmentId(int appointmentId) {
        if (appointmentId <= 0) return null;
        return billDAO.getBillByAppointmentId(appointmentId);
    }

    public List<Bill> getAllBills() {
        return billDAO.getAllBills();
    }

    public boolean updatePaymentStatus(int billId, String paymentStatus) {
        if (billId <= 0 || paymentStatus == null) return false;

        if (!paymentStatus.equalsIgnoreCase("PAID") &&
            !paymentStatus.equalsIgnoreCase("PENDING")) {
            return false;
        }

        return billDAO.updatePaymentStatus(billId, paymentStatus);
    }

    public Bill getBillById(int billId) {
        if (billId <= 0) return null;
        return billDAO.getBillById(billId);
    }

    public List<Bill> getBillsByPaymentStatus(String status) {
        if (status == null ||
            (!status.equalsIgnoreCase("PAID") &&
             !status.equalsIgnoreCase("PENDING"))) {
            return List.of();
        }

        return billDAO.getBillsByPaymentStatus(status);
    }
}
