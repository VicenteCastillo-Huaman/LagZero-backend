package com.lagzero.backend.controller;

import com.lagzero.backend.model.Boleta;
import com.lagzero.backend.repository.BoletaRepository;
import com.lagzero.backend.repository.ProductoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/boletas")
@CrossOrigin(origins = "http://localhost:5173")
public class BoletaController {

    private final BoletaRepository boletaRepo;
    private final ProductoRepository productoRepo;

    public BoletaController(BoletaRepository boletaRepo, ProductoRepository productoRepo) {
        this.boletaRepo = boletaRepo;
        this.productoRepo = productoRepo;
    }

    @GetMapping
    public List<Boleta> listar() {
        return boletaRepo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Boleta> obtenerPorId(@PathVariable Long id) {
        return boletaRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Boleta crear(@RequestBody Map<String, Object> payload) {
        Boleta boleta = new Boleta();
        boleta.setUsuarioEmail(String.valueOf(payload.getOrDefault("usuarioEmail", "cliente@lagzero.cl")));
        boleta.setMetodoPago(String.valueOf(payload.getOrDefault("metodoPago", "Mercado Pago")));
        boleta.setTotal(Integer.parseInt(String.valueOf(payload.getOrDefault("total", 0))));

        Object detallesObj = payload.get("detalles");
        StringBuilder resumen = new StringBuilder();

        if (detallesObj instanceof List<?> detalles) {
            for (Object itemObj : detalles) {
                if (itemObj instanceof Map<?, ?> d) {
                    Long prodId = Long.valueOf(String.valueOf(d.get("productoId")));
                    int cant = Integer.parseInt(String.valueOf(d.get("cantidad")));
                    resumen.append(cant).append("x ").append(d.get("nombreProducto")).append("; ");

                    productoRepo.findById(prodId).ifPresent(p -> {
                        p.setStock(Math.max(0, p.getStock() - cant));
                        productoRepo.save(p);
                    });
                }
            }
        }

        boleta.setResumenItems(resumen.toString());
        return boletaRepo.save(boleta);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Boleta> actualizar(@PathVariable Long id, @RequestBody Boleta datos) {
        return boletaRepo.findById(id).map(b -> {
            b.setUsuarioEmail(datos.getUsuarioEmail());
            b.setMetodoPago(datos.getMetodoPago());
            b.setTotal(datos.getTotal());
            b.setResumenItems(datos.getResumenItems());
            return ResponseEntity.ok(boletaRepo.save(b));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Boleta> actualizarParcial(@PathVariable Long id, @RequestBody Map<String, Object> cambios) {
        return boletaRepo.findById(id).map(b -> {
            if (cambios.containsKey("metodoPago")) b.setMetodoPago(String.valueOf(cambios.get("metodoPago")));
            if (cambios.containsKey("total")) b.setTotal(Integer.parseInt(String.valueOf(cambios.get("total"))));
            if (cambios.containsKey("resumenItems")) b.setResumenItems(String.valueOf(cambios.get("resumenItems")));
            return ResponseEntity.ok(boletaRepo.save(b));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!boletaRepo.existsById(id)) return ResponseEntity.notFound().build();
        boletaRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}