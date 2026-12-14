package com.lagzero.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.*;

@RestController
@RequestMapping("/api/v1/pagos")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Pagos", description = "Integración con Mercado Pago Checkout Pro")
public class PagoController {

    @Value("${mercadopago.access.token}")
    private String mpAccessToken;

    @GetMapping("/estado/{id}")
    @Operation(summary = "Consultar el estado de un pago por ID")
    public ResponseEntity<?> consultarPago(@PathVariable String id) {
        try {
            RestClient restClient = RestClient.create();
            Map<?, ?> pago = restClient.get()
                    .uri("https://api.mercadopago.com/v1/payments/" + id)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + mpAccessToken)
                    .retrieve()
                    .body(Map.class);
            return ResponseEntity.ok(pago);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "No se pudo consultar el pago: " + e.getMessage()));
        }
    }

    @PostMapping("/crear-preferencia")
    @Operation(summary = "Crear preferencia de pago en Mercado Pago y obtener init_point")
    public ResponseEntity<?> crearPreferencia(@RequestBody Map<String, Object> payload) {
        try {
            Object itemsObj = payload.get("items");
            List<Object> itemsMP = new ArrayList<>();

            if (itemsObj instanceof List<?> itemsEntrada) {
                for (Object itemRaw : itemsEntrada) {
                    if (itemRaw instanceof Map<?, ?> item) {
                        Map<String, Object> mpItem = new HashMap<>();
                        mpItem.put("id", String.valueOf(item.get("id")));
                        mpItem.put("title", item.get("title"));
                        mpItem.put("quantity", Integer.parseInt(String.valueOf(item.get("quantity"))));
                        long precioClp = Math.round(Double.parseDouble(String.valueOf(item.get("unit_price"))));
                        mpItem.put("unit_price", precioClp);
                        mpItem.put("currency_id", "CLP");
                        itemsMP.add(mpItem);
                    }
                }
            }

            Map<String, String> backUrls = new HashMap<>();
            backUrls.put("success", "http://localhost:5173/carrito?pago=exito");
            backUrls.put("failure", "http://localhost:5173/carrito?pago=error");
            backUrls.put("pending", "http://localhost:5173/carrito?pago=pendiente");

            Map<String, Object> payer = new HashMap<>();
            payer.put("email", "comprador_prueba_lagzero@testuser.com");

            Map<String, Object> body = new HashMap<>();
            body.put("items", itemsMP);
            body.put("back_urls", backUrls);
            body.put("payer", payer);

            RestClient restClient = RestClient.create();
            Map<?, ?> respuestaMP = restClient.post()
                    .uri("https://api.mercadopago.com/checkout/preferences")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + mpAccessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            return ResponseEntity.ok(respuestaMP);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error Mercado Pago: " + e.getMessage()));
        }
    }

    @PutMapping("/preferencia/{id}")
    @Operation(summary = "Actualizar una preferencia de pago por ID")
    public ResponseEntity<?> actualizarPreferencia(@PathVariable String id, @RequestBody Map<String, Object> body) {
        try {
            RestClient restClient = RestClient.create();
            Map<?, ?> respuesta = restClient.put()
                    .uri("https://api.mercadopago.com/checkout/preferences/" + id)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + mpAccessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);
            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "No se pudo actualizar la preferencia: " + e.getMessage()));
        }
    }

    @DeleteMapping("/cancelar/{id}")
    @Operation(summary = "Cancelar un pago pendiente por ID")
    public ResponseEntity<?> cancelarPago(@PathVariable String id) {
        try {
            RestClient restClient = RestClient.create();
            Map<?, ?> respuesta = restClient.put()
                    .uri("https://api.mercadopago.com/v1/payments/" + id)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + mpAccessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("status", "cancelled"))
                    .retrieve()
                    .body(Map.class);
            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "No se pudo cancelar el pago: " + e.getMessage()));
        }
    }
}