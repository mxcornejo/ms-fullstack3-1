package com.tienda.microservicio.config;

import com.tienda.microservicio.model.Producto;
import com.tienda.microservicio.model.Usuario;
import com.tienda.microservicio.repository.ProductoRepository;
import com.tienda.microservicio.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;

/**
 * Carga datos iniciales en la base de datos si las tablas están vacías.
 * Usuarios: admin (ROLE_ADMIN) / juan.perez (ROLE_CLIENTE) / maria.gonzalez
 * (ROLE_CLIENTE)
 * Productos: 7 artículos de tecnología y gaming.
 */
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(ProductoRepository productoRepo,
            UsuarioRepository usuarioRepo,
            PasswordEncoder passwordEncoder) {
        return args -> {

            // ── Usuarios iniciales ──────────────────────────────────────────
            if (usuarioRepo.count() == 0) {

                // Administrador: contraseña "admin123"
                Usuario admin = new Usuario();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRol("ROLE_ADMIN");
                admin.setEmail("admin@tienda.com");
                usuarioRepo.save(admin);

                // Cliente 1: contraseña "cliente123"
                Usuario cliente1 = new Usuario();
                cliente1.setUsername("juan.perez");
                cliente1.setPassword(passwordEncoder.encode("cliente123"));
                cliente1.setRol("ROLE_CLIENTE");
                cliente1.setEmail("juan.perez@email.com");
                usuarioRepo.save(cliente1);

                // Cliente 2: contraseña "cliente123"
                Usuario cliente2 = new Usuario();
                cliente2.setUsername("maria.gonzalez");
                cliente2.setPassword(passwordEncoder.encode("cliente123"));
                cliente2.setRol("ROLE_CLIENTE");
                cliente2.setEmail("maria.gonzalez@email.com");
                usuarioRepo.save(cliente2);
            }

            // ── Productos iniciales (mínimo 5, se cargan 7) ─────────────────
            if (productoRepo.count() == 0) {
                List<Producto> productos = List.of(
                        build("Laptop Gaming ASUS ROG Strix G16",
                                "Laptop para gaming con procesador Intel Core i7-13650HX, 16 GB RAM DDR5, 512 GB SSD NVMe, pantalla 165 Hz",
                                new BigDecimal("1299.99"), 15, "Computación"),

                        build("Mouse Inalámbrico Logitech MX Master 3S",
                                "Mouse ergonómico inalámbrico con sensor de 8 000 DPI, scroll electromagnético y hasta 70 días de batería",
                                new BigDecimal("99.99"), 50, "Periféricos"),

                        build("Teclado Mecánico Corsair K70 RGB Pro",
                                "Teclado mecánico TKL con switches Cherry MX Speed, retroiluminación RGB per-key y reposamuñecas magnético",
                                new BigDecimal("149.99"), 30, "Periféricos"),

                        build("Monitor 4K Samsung Odyssey G7 32\"",
                                "Monitor UHD 4K de 32 pulgadas, panel VA curvo 1000R, 144 Hz, HDR600, FreeSync Premium Pro",
                                new BigDecimal("449.99"), 10, "Monitores"),

                        build("Audífonos Sony WH-1000XM5",
                                "Audífonos inalámbricos over-ear con cancelación de ruido líder en la industria, 30 h de batería, carga rápida",
                                new BigDecimal("379.99"), 25, "Audio"),

                        build("Silla Gamer DXRacer Formula Series",
                                "Silla ergonómica para gaming con respaldo reclinable hasta 135°, cojines lumbar y cervical incluidos, estructura de acero",
                                new BigDecimal("329.99"), 8, "Mobiliario"),

                        build("Webcam Logitech StreamCam Full HD",
                                "Cámara web Full HD 1080p / 60 fps con autoenfoque AI, corrección de iluminación y conexión USB-C",
                                new BigDecimal("149.99"), 40, "Periféricos"));
                productoRepo.saveAll(productos);
            }
        };
    }

    private Producto build(String nombre, String desc, BigDecimal precio, int stock, String cat) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setDescripcion(desc);
        p.setPrecio(precio);
        p.setStock(stock);
        p.setCategoria(cat);
        return p;
    }
}
