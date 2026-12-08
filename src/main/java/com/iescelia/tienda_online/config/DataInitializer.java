package com.iescelia.tienda_online.config;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.iescelia.tienda_online.model.AppUser;
import com.iescelia.tienda_online.model.Brand;
import com.iescelia.tienda_online.model.Category;
import com.iescelia.tienda_online.model.Order;
import com.iescelia.tienda_online.model.OrderStatus;
import com.iescelia.tienda_online.model.Product;
import com.iescelia.tienda_online.model.Role;
import com.iescelia.tienda_online.model.Tag;
import com.iescelia.tienda_online.repository.AppUserRepository;
import com.iescelia.tienda_online.repository.BrandRepository;
import com.iescelia.tienda_online.repository.CategoryRepository;
import com.iescelia.tienda_online.repository.OrderRepository;
import com.iescelia.tienda_online.repository.ProductRepository;
import com.iescelia.tienda_online.repository.RoleRepository;
import com.iescelia.tienda_online.repository.TagRepository;
import com.iescelia.tienda_online.service.OrderService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final AppUserRepository appUserRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final TagRepository tagRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (!isDatabaseEmpty()) {
            return;
        }

        // 1. Roles y usuarios de prueba
        Role adminRole = createRole("ADMIN");
        Role gestorRole = createRole("GESTOR");
        Role clienteRole = createRole("CLIENTE");

        createUser("admin", "admin@tienda.com", "admin123", adminRole);
        createUser("gestor", "gestor@tienda.com", "gestor123", gestorRole);
        AppUser cliente = createUser("cliente", "cliente@tienda.com", "cliente123", clienteRole);

        // 2. Categorías (4)
        Category portatiles = createCategory("Portátiles", "Ordenadores portátiles para trabajo, estudio y gaming");
        Category smartphones = createCategory("Smartphones", "Teléfonos móviles de última generación");
        Category audio = createCategory("Audio", "Auriculares, altavoces y barras de sonido");
        Category perifericos = createCategory("Periféricos", "Ratones, teclados, monitores y accesorios");

        // 3. Marcas (4)
        Brand apple = createBrand("Apple", "Estados Unidos");
        Brand samsung = createBrand("Samsung", "Corea del Sur");
        Brand sony = createBrand("Sony", "Japón");
        Brand logitech = createBrand("Logitech", "Suiza");

        // 4. Etiquetas (6)
        Tag oferta = createTag("Oferta");
        Tag novedad = createTag("Novedad");
        Tag gaming = createTag("Gaming");
        Tag inalambrico = createTag("Inalámbrico");
        Tag topVentas = createTag("Top Ventas");
        Tag profesional = createTag("Profesional");

        // 5. Productos (12 con etiquetas)
        Product macbookAir = createProduct(
                "MacBook Air M3 13\"",
                "Portátil ligero con chip Apple M3, 16 GB RAM y 512 GB SSD",
                new BigDecimal("1299.00"), 15, portatiles, apple, List.of(novedad, profesional, topVentas));

        createProduct(
                "Samsung Galaxy Book4 Pro",
                "Portátil ultraligero con pantalla AMOLED 3K de 14 pulgadas",
                new BigDecimal("1499.00"), 10, portatiles, samsung, List.of(novedad, profesional));

        createProduct(
                "MacBook Pro 16\" M3 Max",
                "Estación de trabajo portátil de alto rendimiento para creación y desarrollo",
                new BigDecimal("2899.00"), 8, portatiles, apple, List.of(profesional));

        Product iphone16 = createProduct(
                "iPhone 16 Pro",
                "Smartphone con chip A18 Pro, cámara triple de 48 MP y titanio",
                new BigDecimal("1219.00"), 25, smartphones, apple, List.of(novedad, topVentas));

        createProduct(
                "Samsung Galaxy S24 Ultra",
                "Smartphone con S Pen integrado, pantalla Dynamic AMOLED 2X y zoom 5x",
                new BigDecimal("1349.00"), 20, smartphones, samsung, List.of(topVentas, profesional));

        createProduct(
                "Sony Xperia 1 VI",
                "Smartphone enfocado en fotografía y audio de alta resolución",
                new BigDecimal("1199.00"), 12, smartphones, sony, List.of(novedad, oferta));

        Product wh1000xm5 = createProduct(
                "Sony WH-1000XM5",
                "Auriculares inalámbricos con cancelación de ruido líder en su clase",
                new BigDecimal("349.90"), 30, audio, sony, List.of(inalambrico, topVentas, oferta));

        Product airpodsPro = createProduct(
                "Apple AirPods Pro 2",
                "Auriculares intraurales inalámbricos con cancelación activa de ruido y USB-C",
                new BigDecimal("279.00"), 40, audio, apple, List.of(inalambrico, topVentas));

        createProduct(
                "Samsung Galaxy Buds3 Pro",
                "Auriculares inalámbricos Hi-Fi con audio adaptativo",
                new BigDecimal("229.00"), 28, audio, samsung, List.of(inalambrico, novedad, oferta));

        Product mxMaster = createProduct(
                "Logitech MX Master 3S",
                "Ratón ergonómico inalámbrico con sensor de 8000 DPI y clics silenciosos",
                new BigDecimal("109.99"), 35, perifericos, logitech, List.of(inalambrico, profesional, topVentas));

        createProduct(
                "Logitech G Pro X TKL",
                "Teclado mecánico compacto inalámbrico diseñado para esports",
                new BigDecimal("199.00"), 18, perifericos, logitech, List.of(gaming, inalambrico, novedad));

        createProduct(
                "Sony INZONE M9",
                "Monitor gaming 4K IPS de 27 pulgadas y 144 Hz",
                new BigDecimal("899.00"), 9, perifericos, sony, List.of(gaming, oferta));

        // 6. Pedidos de ejemplo para el usuario cliente (2)
        Order pedido1 = orderService.createOrder(cliente.getId(), Map.of(
                iphone16.getId(), 1,
                airpodsPro.getId(), 1
        ));
        orderService.updateStatus(pedido1.getId(), OrderStatus.SHIPPED);

        orderService.createOrder(cliente.getId(), Map.of(
                macbookAir.getId(), 1,
                mxMaster.getId(), 2,
                wh1000xm5.getId(), 1
        ));
    }

    private boolean isDatabaseEmpty() {
        return roleRepository.count() == 0
                && appUserRepository.count() == 0
                && categoryRepository.count() == 0
                && brandRepository.count() == 0
                && tagRepository.count() == 0
                && productRepository.count() == 0
                && orderRepository.count() == 0;
    }

    private Role createRole(String name) {
        Role role = new Role();
        role.setName(name);
        return roleRepository.save(role);
    }

    private AppUser createUser(String username, String email, String rawPassword, Role role) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setEnabled(true);
        user.setRoles(new ArrayList<>(List.of(role)));
        return appUserRepository.save(user);
    }

    private Category createCategory(String name, String description) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        return categoryRepository.save(category);
    }

    private Brand createBrand(String name, String country) {
        Brand brand = new Brand();
        brand.setName(name);
        brand.setCountry(country);
        return brandRepository.save(brand);
    }

    private Tag createTag(String name) {
        Tag tag = new Tag();
        tag.setName(name);
        return tagRepository.save(tag);
    }

    private Product createProduct(
            String name,
            String description,
            BigDecimal price,
            int stock,
            Category category,
            Brand brand,
            List<Tag> tags) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStock(stock);
        product.setCategory(category);
        product.setBrand(brand);
        product.setTags(new ArrayList<>(tags));
        return productRepository.save(product);
    }
}
