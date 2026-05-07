package com.hotel.repository;

import com.hotel.model.Employe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeRepository extends JpaRepository<Employe, Long> {

    List<Employe> findByDepartement(String departement);

    // Retourne tous les employés dont le salaire est supérieur au seuil donné
    @Query("SELECT e FROM Employe e WHERE e.salaire > :seuil")
    List<Employe> findBySalaireSuperieurA(@Param("seuil") double seuil);
}
