package com.lagzero.backend.controller;

import com.lagzero.backend.model.Usuario;
import com.lagzero.backend.repository.UsuarioRepository;
import com.lagzero.backend.security.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Autenticación", description = "Registro e inicio de sesión con JWT")
public class AuthController {

    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UsuarioRepository usuarioRepo, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.usuarioRepo = usuarioRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar un nuevo usuario y generar su token JWT")
    public ResponseEntity<?> register(@RequestBody Map<String, String> req) {
        String nombre = req.get("nombre");
        String email = req.get("email");
        String password = req.get("password");

        if (usuarioRepo.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Ese correo ya está registrado"));
        }

        Usuario nuevo = new Usuario(nombre, email, passwordEncoder.encode(password), "CLIENTE");
        usuarioRepo.save(nuevo);
        String token = jwtUtil.generarToken(nuevo.getEmail(), nuevo.getRol());
        return ResponseEntity.ok(Map.of(
                "mensaje", "Cuenta creada correctamente",
                "token", token,
                "nombre", nuevo.getNombre(),
                "email", nuevo.getEmail(),
                "rol", nuevo.getRol()
        ));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y obtener token JWT")
    public ResponseEntity<?> login(@RequestBody Map<String, String> req) {
        String email = req.get("email");
        String password = req.get("password");

        return usuarioRepo.findByEmail(email)
                .filter(u -> passwordEncoder.matches(password, u.getPassword()))
                .map(u -> ResponseEntity.ok(Map.of(
                        "id", u.getId(),
                        "token", jwtUtil.generarToken(u.getEmail(), u.getRol()),
                        "nombre", u.getNombre(),
                        "email", u.getEmail(),
                        "rol", u.getRol()
                )))
                .orElse(ResponseEntity.status(401).body(Map.of("error", "Credenciales incorrectas")));
    }

    @PostMapping("/google")
    @Operation(summary = "Iniciar sesión con Google OAuth 2.0 y obtener token JWT")
    public ResponseEntity<?> loginGoogle(@RequestBody Map<String, String> req) {
        String email = req.get("email");
        String nombre = req.getOrDefault("nombre", "Usuario Google");

        Usuario usuario = usuarioRepo.findByEmail(email).orElseGet(() -> {
            Usuario nuevoGoogle = new Usuario(
                    nombre,
                    email,
                    passwordEncoder.encode(UUID.randomUUID().toString()),
                    "CLIENTE"
            );
            return usuarioRepo.save(nuevoGoogle);
        });

        String token = jwtUtil.generarToken(usuario.getEmail(), usuario.getRol());
        return ResponseEntity.ok(Map.of(
                "id", usuario.getId(),
                "token", token,
                "nombre", usuario.getNombre(),
                "email", usuario.getEmail(),
                "rol", usuario.getRol()
        ));
    }
}