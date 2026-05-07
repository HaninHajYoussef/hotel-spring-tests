package com.hotel.controller;

import com.hotel.dto.EmployeDTO;
import com.hotel.model.Employe;
import com.hotel.service.EmployeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employes")
public class EmployeController {

    private final EmployeService service;

    public EmployeController(EmployeService service) {
        this.service = service;
    }

    // GET /api/employes → liste de tous les employés
    @GetMapping
    public List<Employe> listerTous() {
        return service.listerTous();
    }

    // GET /api/employes/{id} → un employé ou 404
    @GetMapping("/{id}")
    public ResponseEntity<Employe> trouverParId(@PathVariable Long id) {
        Employe employe = service.trouverParId(id);
        return ResponseEntity.ok(employe);
    }

    // POST /api/employes → crée un employé (nom obligatoire, salaire > 0)
    @PostMapping
    public ResponseEntity<Employe> creer(@Valid @RequestBody EmployeDTO dto) {
        Employe employe = service.creer(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(employe);
    }

    // DELETE /api/employes/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
