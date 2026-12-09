package com.hospital.api;

import java.io.IOException;

import com.hospital.model.Bill;
import com.hospital.service.BillService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/api/bills/*")
public class BillServlet extends ApiServlet {
    private final BillService service = new BillService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = request.getPathInfo();
        if (path == null || "/".equals(path)) {
            String status = request.getParameter("status");
            send(response, 200, status == null || status.isBlank()
                    ? service.getAllBills() : service.getBillsByPaymentStatus(status));
            return;
        }
        if (path.startsWith("/appointment/")) {
            int id = parseTail(path, "/appointment/");
            Bill bill = id > 0 ? service.getBillByAppointmentId(id) : null;
            if (bill == null) message(response, 404, "Bill not found for appointment");
            else send(response, 200, bill);
            return;
        }
        int id = pathId(request);
        Bill bill = id > 0 ? service.getBillById(id) : null;
        if (bill == null) message(response, 404, "Bill not found");
        else send(response, 200, bill);
    }

    private int parseTail(String path, String prefix) {
        try {
            String value = path.substring(prefix.length());
            return value.matches("\\d+") ? Integer.parseInt(value) : -1;
        } catch (RuntimeException exception) {
            return -1;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            if (service.generateBill(read(request, Bill.class))) message(response, 201, "Bill generated");
            else message(response, 400, "Bill is invalid or already exists for that appointment");
        } catch (IOException | RuntimeException exception) {
            message(response, 400, "Invalid bill request");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = request.getPathInfo();
        int id = path != null && path.endsWith("/status")
                ? parseTail(path.substring(0, path.length() - "/status".length()), "/")
                : -1;
        try {
            PaymentUpdate update = read(request, PaymentUpdate.class);
            if (id <= 0) message(response, 400, "Use /api/bills/{id}/status");
            else if (service.updatePaymentStatus(id, update.status())) message(response, 200, "Payment status updated");
            else message(response, 400, "Payment status must be PAID or PENDING");
        } catch (IOException | RuntimeException exception) {
            message(response, 400, "Invalid payment status request");
        }
    }

    private record PaymentUpdate(String status) { }
}
