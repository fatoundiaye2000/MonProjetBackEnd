package com.example.demo.controller;

import com.example.demo.dto.EvenementDTO;
import com.example.demo.service.EvenementServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/evenements")
@CrossOrigin(origins = "http://localhost:4200")
public class EvenementController {
    
    @Autowired
    private EvenementServiceImpl evenementService;

    @GetMapping("/all")
    public List<EvenementDTO> getAllEvenements() {
        return evenementService.findAll();
    }

    @GetMapping("/getById/{id}")
    public EvenementDTO getEvenementById(@PathVariable Long id) {
        return evenementService.findById(id);
    }

    @PostMapping("/save")
    public void createEvenement(@RequestBody EvenementDTO evenementDTO) {
        evenementService.save(evenementDTO);
    }

    @PutMapping("/update")
    public void updateEvenement(@RequestBody EvenementDTO evenementDTO) {
        evenementService.update(evenementDTO);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEvenement(@PathVariable Long id) {
        evenementService.deleteById(id);
    }


}