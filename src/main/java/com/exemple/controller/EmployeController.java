package com.exemple.controller;

import com.exemple.employe.Employe;
import com.exemple.employe.EmployeRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employes")
public class EmployeController {

    private final EmployeRepository employeRepository;

    public EmployeController(EmployeRepository employeRepository) {
        this.employeRepository = employeRepository;
    }

    // GET /api/employes → liste de tous les employés
    @GetMapping
    public List<Employe> listerTous() {
        return employeRepository.findAll();
    }

    // GET /api/employes/{id} → un employé ou 404
    @GetMapping("/{id}")
    public ResponseEntity<Employe> trouverParId(@PathVariable Long id) {
        Employe employe = employeRepository.findById(id)
                .orElseThrow(() -> new EmployeNotFoundException(id));
        return ResponseEntity.ok(employe);
    }

    // POST /api/employes → crée un employé
    @PostMapping
    public ResponseEntity<Employe> creer(@Valid @RequestBody EmployeDTO dto) {
        Employe employe = new Employe(dto.getNom(), dto.getDepartement(), dto.getSalaire());
        Employe sauvegarde = employeRepository.save(employe);
        return ResponseEntity.status(HttpStatus.CREATED).body(sauvegarde);
    }

    // DELETE /api/employes/{id} → supprime un employé
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        if (!employeRepository.existsById(id)) {
            throw new EmployeNotFoundException(id);
        }
        employeRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Gestionnaire d'exception
    @ExceptionHandler(EmployeNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<String> handleEmployeNotFound(EmployeNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
}