package com.exemple.controller;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class EmployeService {

    private final List<Employe> employes = new ArrayList<>();
    private final AtomicLong compteur = new AtomicLong(1);

    public EmployeService() {
        // Données initiales
        employes.add(new Employe(compteur.getAndIncrement(), "Salah", "Informatique", 3500.0));
        employes.add(new Employe(compteur.getAndIncrement(), "Eya", "RH", 2800.0));
        employes.add(new Employe(compteur.getAndIncrement(), "Amar", "Informatique", 4200.0));
    }

    public List<Employe> findAll() {
        return new ArrayList<>(employes);
    }

    public Employe findById(Long id) {
        return employes.stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new EmployeNotFoundException(id));
    }

    public Employe create(EmployeDTO dto) {
        Employe employe = new Employe();
        employe.setId(compteur.getAndIncrement());
        employe.setNom(dto.getNom());
        employe.setDepartement(dto.getDepartement());
        employe.setSalaire(dto.getSalaire());
        employes.add(employe);
        return employe;
    }
}
