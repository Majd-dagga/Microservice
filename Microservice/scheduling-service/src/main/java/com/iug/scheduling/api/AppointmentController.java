package com.iug.scheduling.api;

import com.iug.scheduling.client.PatientClient;
import com.iug.scheduling.client.PatientResponse;
import com.iug.scheduling.dto.BookAppointmentRequest;
import com.iug.scheduling.model.Appointment;
import com.iug.scheduling.repo.AppointmentRepository;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    private final AppointmentRepository repo;
    private final PatientClient patientClient;

    public AppointmentController(AppointmentRepository repo, PatientClient patientClient) {
        this.repo = repo;
        this.patientClient = patientClient;
    }

    @GetMapping
    public ResponseEntity<List<Appointment>> findAll() {
        return ResponseEntity.ok(repo.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Appointment> findById(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Appointment> create(@RequestBody BookAppointmentRequest req) {
        try {
            PatientResponse patient = patientClient.findById(req.getPatientId());
            if (patient == null || patient.getId() == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found");
            }
            Appointment a = new Appointment();
            a.setPatientId(req.getPatientId());
            a.setDoctorId(req.getDoctorId());
            a.setSlot(req.getSlot());
            a.setReason(req.getReason());
            a.setStatus("BOOKED");
            return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(a));
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found in patient-service");
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Error calling patient-service: " + e.getMessage());
        } catch (ResponseStatusException rse) {
            throw rse;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error creating appointment: " + e.getMessage());
        }
    }
}
