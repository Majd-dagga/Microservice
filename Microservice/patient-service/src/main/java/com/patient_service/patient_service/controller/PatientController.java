
package com.patient_service.patient_service.controller;




import com.patient_service.patient_service.model.Patient;
import com.patient_service.patient_service.repo.PatientRepository;
import com.patient_service.patient_service.services.PatientServiceApplication;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/patients")

public class PatientController {

    private final PatientRepository repo;

    public PatientController(PatientRepository repo) {
        this.repo = repo;
    }

    
    @GetMapping
    public ResponseEntity<List<Patient>> findAll() {
        return ResponseEntity.ok(repo.findAll());
    }


    @GetMapping("/{id}")
    public ResponseEntity<Patient> get(@PathVariable Long id) {
        return repo.findById(id)
                   .map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }


    @PostMapping
    public ResponseEntity<Patient> create(@Valid @RequestBody PatientServiceApplication req) {
        Patient p = new Patient();
        p.setNationalId(req.getNationalId());
        p.setFullName(req.getFullName());
        p.setPhone(req.getPhone());
        p.setEmail(req.getEmail());
        return ResponseEntity.status(201).body(repo.save(p));
    }
    
    
}


