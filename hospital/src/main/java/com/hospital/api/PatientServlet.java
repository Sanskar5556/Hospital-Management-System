package com.hospital.api;

import java.io.IOException;

import com.hospital.model.Patient;
import com.hospital.service.PatientService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/api/patients/*")
public class PatientServlet extends ApiServlet {
    private final PatientService service = new PatientService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (request.getPathInfo() == null || "/".equals(request.getPathInfo())) {
            send(response, 200, service.getAllPatients());
            return;
        }
        int id = pathId(request);
        Patient patient = id > 0 ? service.getPatientById(id) : null;
        if (patient == null) message(response, 404, "Patient not found");
        else send(response, 200, patient);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Patient patient = read(request, Patient.class);
            if (service.addPatient(patient)) message(response, 201, "Patient added");
            else message(response, 400, "Patient details are invalid or could not be saved");
        } catch (IOException | RuntimeException exception) {
            message(response, 400, "Invalid patient request");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = pathId(request);
        try {
            Patient patient = read(request, Patient.class);
            patient.setPatientId(id);
            if (id <= 0) message(response, 400, "A valid patient ID is required");
            else if (service.updatePatient(patient)) message(response, 200, "Patient updated");
            else message(response, 400, "Patient could not be updated");
        } catch (IOException | RuntimeException exception) {
            message(response, 400, "Invalid patient request");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = pathId(request);
        if (id <= 0) message(response, 400, "A valid patient ID is required");
        else if (service.deletePatient(id)) message(response, 200, "Patient deleted");
        else message(response, 404, "Patient could not be deleted");
    }
}
