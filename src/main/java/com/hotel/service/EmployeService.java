package com.hotel.service;

import com.hotel.dto.EmployeDTO;
import com.hotel.exception.EmployeNotFoundException;
import com.hotel.model.Employe;
import com.hotel.repository.EmployeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeService {

    private final EmployeRepository repository;

    public EmployeService(EmployeRepository repository) {
        this.repository = repository;
    }

    public List<Employe> listerTous() {
        return repository.findAll();
    }

    public Employe trouverParId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EmployeNotFoundException("Employé introuvable : " + id));
    }

    public Employe creer(EmployeDTO dto) {
        Employe employe = new Employe(dto.getNom(), dto.getDepartement(), dto.getSalaire());
        return repository.save(employe);
    }

    public void supprimer(Long id) {
        if (!repository.existsById(id)) {
            throw new EmployeNotFoundException("Employé introuvable : " + id);
        }
        repository.deleteById(id);
    }
}
