package cl.duoc.fortepiano.config;

import cl.duoc.fortepiano.entity.Categoria;
import cl.duoc.fortepiano.entity.Producto;
import cl.duoc.fortepiano.repository.CategoriaRepository;
import cl.duoc.fortepiano.repository.ProductoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CatalogoSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CatalogoSeeder.class);

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CatalogoSeeder(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    @Override
    public void run(String... args) {
        sembrarCategorias();
        sembrarProductos();
    }

    private void sembrarCategorias() {
        if (categoriaRepository.count() > 0) {
            log.info("CatalogoSeeder: las categorias ya existen, no se insertan nuevamente");
            return;
        }

        List<Categoria> categorias = List.of(
                new Categoria(null, "Pianos Acusticos"),
                new Categoria(null, "Pianos Digitales"),
                new Categoria(null, "Sintetizadores"),
                new Categoria(null, "Accesorios"),
                new Categoria(null, "Amplificadores"),
                new Categoria(null, "Partituras"));

        categoriaRepository.saveAll(categorias);
        log.info("CatalogoSeeder: {} categorias insertadas", categorias.size());
    }

    private void sembrarProductos() {
        if (productoRepository.count() > 0) {
            log.info("CatalogoSeeder: los productos ya existen, no se insertan nuevamente");
            return;
        }

        List<Producto> productos = List.of(
                producto("AC-005", "Soporte de Teclado Doble",
                        "Soporte de teclado tipo tijera de metal resistente con altura ajustable, compatible con la mayoria de pianos digitales y teclados.",
                        17990, 10, 3, 4, "productos/prod-soporte-teclado-doble.webp", false, 0, null),
                producto("PD-006", "Yamaha Arius YDP-146 Rosewood",
                        "Piano digital de mueble con teclas contrapesadas GH3, sonido Pure CF Sampling y acabado elegante en palisandro.",
                        699990, 25, 5, 2, "productos/prod-piano-yamaha-arius-ydp-146-rosewood.webp", false, 0, null),
                producto("AD-001", "Funda GTSA Key 61 con Ruedas",
                        "Funda acolchada con ruedas para teclados de 61 teclas, protege tu instrumento del polvo y la humedad durante el transporte.",
                        25000, 15, 4, 4, "productos/prod-funda-gtsa-key-61-ruedas.webp", true, 20, 20000),
                producto("PA-001", "Piano Yamaha B1",
                        "Piano acustico vertical de la serie B, ideal para estudiantes y espacios reducidos. Sonido brillante y mecanismo fiable.",
                        3299000, 5, 2, 1, "productos/prod-piano-yamaha-b10.webp", false, 0, null),
                producto("PD-001", "Yamaha P-45 Negro",
                        "Piano digital de entrada con 88 teclas contrapesadas GHS y tecnologia Pure CF Sampling. Compacto y portatil.",
                        459990, 30, 5, 2, "productos/prod-piano-yamaha-p45-negro.webp", true, 15, 390990),
                producto("SY-001", "Nord Electro 6D 61",
                        "Teclado de escenario premium con 61 teclas, motores de piano, organo y sintetizador. Sonido profesional de referencia.",
                        1899990, 12, 3, 3, "productos/prod-teclado-nord-electro-6d-61.jpg", true, 10, 1709990),
                producto("AD-003", "Pedal de Sustain SP-34",
                        "Pedal de sustain estilo piano con accion progresiva, compatible con la mayoria de pianos y teclados digitales.",
                        15000, 25, 5, 4, "productos/prod-pedal-sp-34.webp", false, 0, null),
                producto("PD-002", "Donner DDP-80 Digital Piano",
                        "Piano digital compacto de 88 teclas contrapesadas con 128 voces de polifonia y diseno moderno en madera.",
                        659990, 18, 4, 2, "productos/prod-piano-donner-ddp-80.webp", true, 20, 527990));

        productoRepository.saveAll(productos);
        log.info("CatalogoSeeder: {} productos insertados", productos.size());
    }

    private Producto producto(String codigo, String nombre, String descripcion, int precio, int stock,
                              int stockCritico, int categoriaId, String imagen, boolean enOferta,
                              int porcentajeDescuento, Integer precioOferta) {
        Producto producto = new Producto();
        producto.setCodigo(codigo);
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(precio);
        producto.setStock(stock);
        producto.setStockCritico(stockCritico);
        producto.setCategoriaId(categoriaId);
        producto.setImagen(imagen);
        producto.setEstado("Activo");
        producto.setEnOferta(enOferta);
        producto.setPorcentajeDescuento(porcentajeDescuento);
        producto.setPrecioOferta(precioOferta);
        return producto;
    }
}
