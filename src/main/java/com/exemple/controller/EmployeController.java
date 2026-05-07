package com.exemple.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employes")
public class EmployeController {

    private final EmployeService employeService;

    public EmployeController(EmployeService employeService) {
        this.employeService = employeService;
    }

    // GET /api/employes → liste de tous les employés
    @GetMapping
    public List<Employe> listerTous() {
        return employeService.findAll();
    }

    // GET /api/employes/{id} → un employé ou 404
    @GetMapping("/{id}")
    public ResponseEntity<Employe> trouverParId(@PathVariable Long id) {
        Employe employe = employeService.findById(id);
        return ResponseEntity.ok(employe);
    }

    // POST /api/employes → crée un employé (nom obligatoire, salaire > 0)
    @PostMapping
    public ResponseEntity<Employe> creer(@Valid @RequestBody EmployeDTO dto) {
        Employe nouvelEmploye = employeService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nouvelEmploye);
    }

    // Gestionnaire d'exception pour EmployeNotFoundException
    @ExceptionHandler(EmployeNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<String> handleEmployeNotFound(EmployeNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
}