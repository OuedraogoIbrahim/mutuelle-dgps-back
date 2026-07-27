package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Controller;

import com.example.gestionmutuelles.Entity.ParametreSysteme;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service.ParametreSystemeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/parametres")
public class ParametreController {

    private final ParametreSystemeService paramService;

    public ParametreController(ParametreSystemeService paramService) {
        this.paramService = paramService;
    }

    // @PostMapping
    // public ResponseEntity<ParametreSysteme> createParametre(@RequestBody ParametreSysteme param, HttpServletRequest request) {
    //     ParametreSysteme saved = paramService.createParametre(param, request.getRemoteAddr());
    //     return ResponseEntity.ok(saved);
    // }

    // @GetMapping("/{id}")
    // public ResponseEntity<ParametreSysteme> getParametre(@PathVariable UUID id) {
    //     return ResponseEntity.ok(paramService.getParametreById(id));
    // }

    // @GetMapping
    // public ResponseEntity<List<ParametreSysteme>> getAllParametres() {
    //     return ResponseEntity.ok(paramService.getAllParametres());
    // }
}
