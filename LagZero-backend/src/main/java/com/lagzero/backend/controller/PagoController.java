package com.lagzero.backend.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.*;

@RestController
@RequestMapping("/api/pagos")
@CrossOrigin(origins = "http://localhost:5173")
public class PagoController {

    @Value("${mercadopago.access.token}")
    private String mpAccessToken;

    @GetMapping("/estado/{paymentId}")
    public ResponseEntity<?> consultarPago(@PathVariable String paymentId) {
        try {
            RestClient restClient = RestClient.create();
            Map<?, ?> pago = restClient.get()
                    .uri("https://api.mercadopago.com/v1/payments/" + paymentId)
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
                        mpItem.put("unit_price", Double.parseDouble(String.valueOf(item.get("unit_price"))));
                        mpItem.put("currency_id", "CLP");
                        itemsMP.add(mpItem);
                    }
                }
            }

            Map<String, String> backUrls = new HashMap<>();
            backUrls.put("success", "http://localhost:5173/carrito?pago=exito");
            backUrls.put("failure", "http://localhost:5173/carrito?pago=error");
            backUrls.put("pending", "http://localhost:5173/carrito?pago=pendiente");

            Map<String, Object> body = new HashMap<>();
            body.put("items", itemsMP);
            body.put("back_urls", backUrls);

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

    @PutMapping("/preferencia/{preferenceId}")
    public ResponseEntity<?> actualizarPreferencia(@PathVariable String preferenceId, @RequestBody Map<String, Object> body) {
        try {
            RestClient restClient = RestClient.create();
            Map<?, ?> respuesta = restClient.put()
                    .uri("https://api.mercadopago.com/checkout/preferences/" + preferenceId)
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

    @PatchMapping("/preferencia/{preferenceId}/expirar")
    public ResponseEntity<?> expirarPreferencia(@PathVariable String preferenceId) {
        try {
            RestClient restClient = RestClient.create();
            Map<String, Object> body = Map.of("expires", true);
            Map<?, ?> respuesta = restClient.put()
                    .uri("https://api.mercadopago.com/checkout/preferences/" + preferenceId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + mpAccessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);
            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Error al expirar preferencia: " + e.getMessage()));
        }
    }

    @DeleteMapping("/cancelar/{paymentId}")
    public ResponseEntity<?> cancelarPago(@PathVariable String paymentId) {
        try {
            RestClient restClient = RestClient.create();
            Map<?, ?> respuesta = restClient.put()
                    .uri("https://api.mercadopago.com/v1/payments/" + paymentId)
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