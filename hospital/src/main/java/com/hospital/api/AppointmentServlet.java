package com.hospital.api;

import java.io.IOException;

import com.hospital.model.Appointment;
import com.hospital.service.AppointmentService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/api/appointments/*")
public class AppointmentServlet extends ApiServlet {
    private final AppointmentService service = new AppointmentService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = request.getPathInfo();
        if (path == null || "/".equals(path)) {
            String patient = request.getParameter("patientId");
            String doctor = request.getParameter("doctorId");
            if (patient != null) {
                int id = queryId(request, "patientId");
                var matches = id > 0 ? service.getAppointmentsByPatientId(id) : java.util.List.<Appointment>of();
                if (doctor != null) {
                    int doctorId = queryId(request, "doctorId");
                    matches = matches.stream().filter(item -> item.getDoctorId() == doctorId).toList();
                }
                send(response, 200, matches);
            } else if (doctor != null) {
                int id = queryId(request, "doctorId");
                send(response, 200, id > 0 ? service.getAppointmentsByDoctorId(id) : java.util.List.of());
            } else send(response, 200, service.getAllAppointments());
            return;
        }
        int id = pathId(request);
        Appointment appointment = id > 0 ? service.getAppointmentById(id) : null;
        if (appointment == null) message(response, 404, "Appointment not found");
        else send(response, 200, appointment);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            if (service.bookAppointment(read(request, Appointment.class))) message(response, 201, "Appointment booked");
            else message(response, 400, "Appointment is invalid or could not be booked");
        } catch (IOException | RuntimeException exception) {
            message(response, 400, "Invalid appointment request");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = pathId(request);
        if (id <= 0) message(response, 400, "A valid appointment ID is required");
        else if (service.cancelAppointment(id)) message(response, 200, "Appointment cancelled");
        else message(response, 404, "Appointment could not be cancelled");
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int id = pathId(request);

        if (id <= 0) {
            message(response, 400, "Invalid appointment ID");
            return;
        }

        try {
            StatusUpdate update = read(request, StatusUpdate.class);

            if (update.status() == null) {
                message(response, 400, "Status is required");
                return;
            }

            if (service.updateAppointmentStatus(id, update.status())) {
                message(response, 200, "Appointment status updated");
            } else {
                message(response, 400, "Could not update appointment status");
            }

        } catch (IOException | RuntimeException exception) {
            message(response, 400, "Invalid appointment request");
        }
    }

    private record StatusUpdate(String status) {}
}
