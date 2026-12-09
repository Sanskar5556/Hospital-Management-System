package com.hospital.api;

import java.io.IOException;

import com.hospital.model.Doctor;
import com.hospital.service.DoctorService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/api/doctors/*")
public class DoctorServlet extends ApiServlet {
    private final DoctorService service = new DoctorService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = request.getPathInfo();
        if (path == null || "/".equals(path)) {
            String specialization = request.getParameter("specialization");
            send(response, 200, specialization == null || specialization.isBlank()
                    ? service.getAllDoctors() : service.getDoctorsBySpecialization(specialization));
            return;
        }
        int id = pathId(request);
        Doctor doctor = id > 0 ? service.getDoctorById(id) : null;
        if (doctor == null) message(response, 404, "Doctor not found");
        else send(response, 200, doctor);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            if (service.addDoctor(read(request, Doctor.class))) message(response, 201, "Doctor added");
            else message(response, 400, "Doctor details are invalid or could not be saved");
        } catch (IOException | RuntimeException exception) {
            message(response, 400, "Invalid doctor request");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = pathId(request);
        try {
            Doctor doctor = read(request, Doctor.class);
            doctor.setDoctorId(id);
            if (id <= 0) message(response, 400, "A valid doctor ID is required");
            else if (service.updateDoctor(doctor)) message(response, 200, "Doctor updated");
            else message(response, 400, "Doctor could not be updated");
        } catch (IOException | RuntimeException exception) {
            message(response, 400, "Invalid doctor request");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = pathId(request);
        if (id <= 0) message(response, 400, "A valid doctor ID is required");
        else if (service.deleteDoctor(id)) message(response, 200, "Doctor deleted");
        else message(response, 404, "Doctor could not be deleted");
    }
}
