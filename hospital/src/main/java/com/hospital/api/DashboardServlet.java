package com.hospital.api;

import java.io.IOException;
import java.util.Map;

import com.hospital.service.AppointmentService;
import com.hospital.service.BillService;
import com.hospital.service.DoctorService;
import com.hospital.service.PatientService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/api/dashboard")
public class DashboardServlet extends ApiServlet {
    private final PatientService patients = new PatientService();
    private final DoctorService doctors = new DoctorService();
    private final AppointmentService appointments = new AppointmentService();
    private final BillService bills = new BillService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        long pending = bills.getAllBills().stream()
                .filter(bill -> "PENDING".equalsIgnoreCase(bill.getPaymentStatus()))
                .count();
        send(response, HttpServletResponse.SC_OK, Map.of(
                "patients", patients.getAllPatients().size(),
                "doctors", doctors.getAllDoctors().size(),
                "appointments", appointments.getAllAppointments().size(),
                "pendingBills", pending));
    }
}
