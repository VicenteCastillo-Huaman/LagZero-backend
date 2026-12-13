package com.lagzero.backend.controller;

import com.lagzero.backend.model.Categoria;
import com.lagzero.backend.repository.CategoriaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = "http://localhost:5173")
public class CategoriaController {

    private final CategoriaRepository categoriaRepo;

    public CategoriaController(CategoriaRepository categoriaRepo) {
        this.categoriaRepo = categoriaRepo;
    }

    @GetMapping
    public List<Categoria> listar() {
        return categoriaRepo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Categoria> obtenerPorId(@PathVariable Long id) {
        return categoriaRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Categoria crear(@RequestBody Categoria categoria) {
        return categoriaRepo.save(categoria);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Categoria> actualizar(@PathVariable Long id, @RequestBody Categoria datos) {
        return categoriaRepo.findById(id).map(c -> {
            c.setNombre(datos.getNombre());
            c.setDescripcion(datos.getDescripcion());
            c.setActiva(datos.getActiva());
            return ResponseEntity.ok(categoriaRepo.save(c));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Categoria> actualizarParcial(@PathVariable Long id, @RequestBody Map<String, Object> cambios) {
        return categoriaRepo.findById(id).map(c -> {
            if (cambios.containsKey("nombre")) c.setNombre(String.valueOf(cambios.get("nombre")));
            if (cambios.containsKey("descripcion")) c.setDescripcion(String.valueOf(cambios.get("descripcion")));
            if (cambios.containsKey("activa")) c.setActiva(Boolean.parseBoolean(String.valueOf(cambios.get("activa"))));
            return ResponseEntity.ok(categoriaRepo.save(c));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!categoriaRepo.existsById(id)) return ResponseEntity.notFound().build();
        categoriaRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}