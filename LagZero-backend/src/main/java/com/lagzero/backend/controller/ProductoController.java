package com.lagzero.backend.controller;

import com.lagzero.backend.model.Producto;
import com.lagzero.backend.repository.ProductoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "http://localhost:5173")
public class ProductoController {

    private final ProductoRepository productoRepo;

    public ProductoController(ProductoRepository productoRepo) {
        this.productoRepo = productoRepo;
    }

    @GetMapping
    public List<Producto> listar() {
        return productoRepo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtenerPorId(@PathVariable Long id) {
        return productoRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Producto crear(@RequestBody Producto producto) {
        return productoRepo.save(producto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizar(@PathVariable Long id, @RequestBody Producto datos) {
        return productoRepo.findById(id).map(p -> {
            p.setNombre(datos.getNombre());
            p.setDescripcion(datos.getDescripcion());
            p.setPrecio(datos.getPrecio());
            p.setPrecioAnterior(datos.getPrecioAnterior());
            p.setStock(datos.getStock());
            p.setCategoriaNombre(datos.getCategoriaNombre());
            p.setOferta(datos.getOferta());
            p.setImagen(datos.getImagen());
            return ResponseEntity.ok(productoRepo.save(p));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Producto> actualizarParcial(@PathVariable Long id, @RequestBody Map<String, Object> cambios) {
        return productoRepo.findById(id).map(p -> {
            if (cambios.containsKey("nombre")) p.setNombre(String.valueOf(cambios.get("nombre")));
            if (cambios.containsKey("descripcion")) p.setDescripcion(String.valueOf(cambios.get("descripcion")));
            if (cambios.containsKey("precio")) p.setPrecio(Integer.parseInt(String.valueOf(cambios.get("precio"))));
            if (cambios.containsKey("stock")) p.setStock(Integer.parseInt(String.valueOf(cambios.get("stock"))));
            if (cambios.containsKey("oferta")) p.setOferta(Boolean.parseBoolean(String.valueOf(cambios.get("oferta"))));
            if (cambios.containsKey("categoriaNombre")) p.setCategoriaNombre(String.valueOf(cambios.get("categoriaNombre")));
            if (cambios.containsKey("imagen")) p.setImagen(String.valueOf(cambios.get("imagen")));
            return ResponseEntity.ok(productoRepo.save(p));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!productoRepo.existsById(id)) return ResponseEntity.notFound().build();
        productoRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}