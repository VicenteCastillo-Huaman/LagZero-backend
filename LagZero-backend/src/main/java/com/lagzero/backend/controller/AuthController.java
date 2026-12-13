package com.lagzero.backend.controller;

import com.lagzero.backend.model.Usuario;
import com.lagzero.backend.repository.UsuarioRepository;
import com.lagzero.backend.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UsuarioRepository usuarioRepo, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.usuarioRepo = usuarioRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/validar-token")
    public ResponseEntity<?> validarToken(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        if (!jwtUtil.validarToken(token)) {
            return ResponseEntity.status(401).body(Map.of("valido", false));
        }
        return ResponseEntity.ok(Map.of(
                "valido", true,
                "email", jwtUtil.extraerEmail(token),
                "rol", jwtUtil.extraerRol(token)
        ));
    }

    @PostMapping("/login")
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

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> req) {
        String nombre = req.get("nombre");
        String email = req.get("email");
        String password = req.get("password");

        if (usuarioRepo.existsByEmail(email)) {
            return ResponseEntity.badRequest().body("Ese correo ya está registrado");
        }

        Usuario nuevo = new Usuario(nombre, email, passwordEncoder.encode(password), "CLIENTE");
        usuarioRepo.save(nuevo);
        return ResponseEntity.ok(Map.of("mensaje", "Cuenta creada correctamente"));
    }

    @PostMapping("/google")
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

    @PutMapping("/perfil/{id}")
    public ResponseEntity<?> actualizarPerfil(@PathVariable Long id, @RequestBody Map<String, String> req) {
        return usuarioRepo.findById(id).map(u -> {
            if (req.containsKey("nombre")) u.setNombre(req.get("nombre"));
            if (req.containsKey("email")) u.setEmail(req.get("email"));
            usuarioRepo.save(u);
            return ResponseEntity.ok(Map.of("mensaje", "Perfil actualizado", "nombre", u.getNombre(), "email", u.getEmail()));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/cambiar-password/{id}")
    public ResponseEntity<?> cambiarPassword(@PathVariable Long id, @RequestBody Map<String, String> req) {
        return usuarioRepo.findById(id).map(u -> {
            String nuevaPass = req.get("password");
            if (nuevaPass == null || nuevaPass.length() < 4) {
                return ResponseEntity.badRequest().body(Map.of("error", "La contraseña debe tener al menos 4 caracteres"));
            }
            u.setPassword(passwordEncoder.encode(nuevaPass));
            usuarioRepo.save(u);
            return ResponseEntity.ok(Map.of("mensaje", "Contraseña actualizada correctamente"));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/cuenta/{id}")
    public ResponseEntity<Void> eliminarCuenta(@PathVariable Long id) {
        if (!usuarioRepo.existsById(id)) return ResponseEntity.notFound().build();
        usuarioRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}