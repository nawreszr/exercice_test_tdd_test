package com.exemple.employe;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EmployeRepository extends JpaRepository<Employe, Long> {

    // Méthode dérivée - Spring Data JPA génère automatiquement la requête
    List<Employe> findByDepartement(String departement);

    // Requête personnalisée avec JPQL
    @Query("SELECT e FROM Employe e WHERE e.salaire > :seuil")
    List<Employe> findBySalaireSuperieurA(@Param("seuil") double seuil);
}