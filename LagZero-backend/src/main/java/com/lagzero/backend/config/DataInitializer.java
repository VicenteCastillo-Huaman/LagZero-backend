package com.lagzero.backend.config;

import com.lagzero.backend.model.Categoria;
import com.lagzero.backend.model.Producto;
import com.lagzero.backend.model.Usuario;
import com.lagzero.backend.repository.CategoriaRepository;
import com.lagzero.backend.repository.ProductoRepository;
import com.lagzero.backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepo;
    private final ProductoRepository productoRepo;
    private final CategoriaRepository categoriaRepo;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepo, ProductoRepository productoRepo, CategoriaRepository categoriaRepo, PasswordEncoder passwordEncoder) {
        this.usuarioRepo = usuarioRepo;
        this.productoRepo = productoRepo;
        this.categoriaRepo = categoriaRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!usuarioRepo.existsByEmail("admin@lagzero.cl")) {
            usuarioRepo.save(new Usuario("Admin LagZero", "admin@lagzero.cl", passwordEncoder.encode("admin"), "ADMIN"));
        }
        if (!usuarioRepo.existsByEmail("cliente@lagzero.cl")) {
            usuarioRepo.save(new Usuario("Cliente Prueba", "cliente@lagzero.cl", passwordEncoder.encode("1234"), "CLIENTE"));
        }

        if (categoriaRepo.count() == 0) {
            categoriaRepo.saveAll(List.of(
                new Categoria("Consolas", "Consolas de última generación PS5, Xbox Series y Nintendo Switch", true),
                new Categoria("Hardware PC", "Tarjetas gráficas, procesadores, placas madre, SSD y fuentes", true),
                new Categoria("Periféricos", "Teclados mecánicos, mouse ultraligeros y headsets eSports", true),
                new Categoria("Monitores", "Monitores gamer OLED e IPS de alta tasa de refresco", true),
                new Categoria("Notebooks Gamer", "Portátiles de alto rendimiento RTX para gaming competitivo", true),
                new Categoria("Sillas Gamer", "Sillas ergonómicas diseñadas para sesiones maratónicas", true)
            ));
        }

        if (productoRepo.count() == 0) {
            productoRepo.saveAll(List.of(
                new Producto("PlayStation 5 Slim 1TB", "Consola Sony PS5 edición estándar con lector Blu-ray 4K, SSD ultrarrápido de 1TB y control DualSense.", 549990, 629990, 12, "Consolas", true, "https://images.unsplash.com/photo-1606813907291-d86efa9b94db?w=800"),
                new Producto("Xbox Series X 1TB Negra", "Potencia nativa 4K a 120 FPS con SSD NVMe de 1TB, Dolby Vision y Quick Resume.", 529990, null, 8, "Consolas", false, "https://images.unsplash.com/photo-1621259182978-fbf93132d53d?w=800"),
                new Producto("Nintendo Switch OLED Blanco", "Pantalla OLED de 7 pulgadas con colores vibrantes, 64GB internos y base con puerto LAN.", 349990, 389990, 15, "Consolas", true, "https://images.unsplash.com/photo-1578303512597-81e6cc155b3e?w=800"),
                new Producto("Control DualSense PS5 Midnight Black", "Control inalámbrico con retroalimentación háptica inmersiva y gatillos adaptativos dinámicos.", 74990, null, 25, "Consolas", false, "https://images.unsplash.com/photo-1592840496694-26d035b52b48?w=800"),
                new Producto("NVIDIA GeForce RTX 4070 Super 12GB", "Arquitectura Ada Lovelace con DLSS 3.5, Frame Generation y Ray Tracing de última generación.", 689990, 749990, 6, "Hardware PC", true, "https://images.unsplash.com/photo-1591488320449-011701bb6704?w=800"),
                new Producto("Procesador AMD Ryzen 7 7800X3D", "El rey del gaming competitivo con 8 núcleos, 16 hilos y tecnología 3D V-Cache de 96MB.", 439990, null, 10, "Hardware PC", false, "https://images.unsplash.com/photo-1555617981-dac3880eac6e?w=800"),
                new Producto("SSD NVMe Samsung 990 PRO 2TB PCIe 4.0", "Velocidades extremas de lectura hasta 7.450 MB/s para tiempos de carga casi instantáneos.", 199990, 239990, 18, "Hardware PC", true, "https://images.unsplash.com/photo-1597872200969-2b65d56bd16b?w=800"),
                new Producto("Memoria RAM Corsair Vengeance RGB 32GB DDR5", "Kit 2x16GB a 6000MHz CL30 optimizado para AMD EXPO e Intel XMP con iluminación dinámica.", 139990, null, 14, "Hardware PC", false, "https://images.unsplash.com/photo-1562976540-1502c2145186?w=800"),
                new Producto("Mouse Logitech G Pro X Superlight 2", "Sensor HERO 2 de 32.000 DPI, switches híbridos Lightforce y peso ultraligero de solo 60g.", 149990, 169990, 20, "Periféricos", true, "https://images.unsplash.com/photo-1527814050087-3793815479db?w=800"),
                new Producto("Teclado Mecánico Razer Huntsman V3 Pro", "Switches ópticos analógicos ajustables con modo Rapid Trigger para ventaja en eSports.", 219990, null, 9, "Periféricos", false, "https://images.unsplash.com/photo-1595225476474-87563907a212?w=800"),
                new Producto("Audífonos HyperX Cloud III Wireless", "Batería de hasta 120 horas, drivers de 53mm inclinados y sonido espacial DTS Headphone:X.", 139990, 159990, 16, "Periféricos", true, "https://images.unsplash.com/photo-1618366712010-f4ae9c647dcb?w=800"),
                new Producto("Micrófono HyperX QuadCast S RGB", "Micrófono condensador USB con montura antivibración, filtro antipop y 4 patrones polares.", 129990, null, 11, "Periféricos", false, "https://images.unsplash.com/photo-1590602847861-f357a9332bbc?w=800"),
                new Producto("Monitor ASUS ROG Swift 27\" OLED 240Hz", "Panel QHD OLED ultrarrápido de 0.03ms con disipador personalizado y G-SYNC compatible.", 899990, 999990, 4, "Monitores", true, "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?w=800"),
                new Producto("Monitor LG UltraGear 27\" IPS 180Hz 1ms", "Resolución QHD 2560x1440, HDR10, cobertura DCI-P3 95% y FreeSync Premium.", 289990, 329990, 13, "Monitores", true, "https://images.unsplash.com/photo-1585792180666-f7347c490ee2?w=800"),
                new Producto("Notebook ASUS ROG Strix G16 RTX 4070", "Intel Core i9-13980HX, 16GB DDR5, 1TB SSD NVMe y pantalla Nebula 16\" QHD 240Hz.", 1799990, 1999990, 5, "Notebooks Gamer", true, "https://images.unsplash.com/photo-1603302576837-37561b2e2302?w=800"),
                new Producto("Silla Gamer Secretlab TITAN Evo Negra", "Soporte lumbar integrado L-ADAPT de 4 direcciones, almohada magnética y cuero híbrido NEO.", 469990, null, 7, "Sillas Gamer", false, "https://images.unsplash.com/photo-1598550476439-6847785fcea6?w=800")
            ));
        }
    }
}