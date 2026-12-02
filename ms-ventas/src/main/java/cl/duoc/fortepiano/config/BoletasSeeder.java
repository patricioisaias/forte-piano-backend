package cl.duoc.fortepiano.config;

import cl.duoc.fortepiano.entity.Boleta;
import cl.duoc.fortepiano.entity.DetalleBoleta;
import cl.duoc.fortepiano.repository.BoletaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BoletasSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(BoletasSeeder.class);

    private final BoletaRepository boletaRepository;

    public BoletasSeeder(BoletaRepository boletaRepository) {
        this.boletaRepository = boletaRepository;
    }

    @Override
    public void run(String... args) {
        if (boletaRepository.count() > 0) {
            log.info("BoletasSeeder: las boletas ya existen, no se insertan nuevamente");
            return;
        }

        List<Boleta> boletas = List.of(
                boleta("BOL-SEED-1001", 1001, "28-10-2026, 11:15:00",
                        "12345678-5", "Camila Silva", "camila@gmail.com",
                        682336, 129644, 811980, "Webpay Plus / Tarjeta de Débito", "Emitida", null,
                        "perfil", "Camila Silva", null,
                        5, "Región de Valparaíso", 5, "Viña del Mar", "Av. Libertad 450", null,
                        item("PD-001", "Yamaha P-45 Negro", 390990, 2),
                        item("AD-003", "Pedal de Sustain SP-34", 15000, 2)),

                boleta("BOL-SEED-1002", 1002, "29-10-2026, 15:40:00",
                        "18765432-7", "Diego Morales", "diego@duoc.cl",
                        633580, 120380, 753960, "Webpay Plus / Tarjeta de Crédito", "Emitida", null,
                        "otra_direccion", "Diego Morales", null,
                        8, "Región del Biobío", 7, "Concepción", "Av. Chacabuco 940, Depto 402", null,
                        item("PD-006", "Yamaha Arius YDP-146 Rosewood", 699990, 1),
                        item("AC-005", "Soporte de Teclado Doble", 17990, 3)),

                boleta("BOL-SEED-1003", 1003, "30-10-2026, 18:05:00",
                        "12345678-5", "Camila Silva", "camila@gmail.com",
                        1436966, 273024, 1709990, "Webpay Plus / Tarjeta de Crédito", "Pendiente",
                        "Problema temporal de conexión bancaria. Pendiente de reintento.",
                        "retiro_tienda", "Camila Silva", null,
                        null, "Región Metropolitana", null, "Providencia",
                        "Casa Matriz Forte & Piano - Av. Providencia 1234", null,
                        item("SY-001", "Nord Electro 6D 61", 1709990, 1)),

                boleta("BOL-SEED-1004", 1004, "31-10-2026, 10:20:00",
                        "18765432-7", "Diego Morales", "diego@duoc.cl",
                        443689, 84301, 527990, "Webpay Plus / Tarjeta de Débito", "Rechazada",
                        "La transacción fue rechazada por la entidad bancaria.",
                        null, null, null, null, null, null, null, null, null,
                        item("PD-002", "Donner DDP-80 Digital Piano", 527990, 1)),

                boleta("BOL-SEED-1005", 1005, "01-11-2026, 14:12:00",
                        "12345678-5", "Camila Silva", "camila@gmail.com",
                        2772269, 526731, 3299000, "Transferencia Bancaria Electrónica", "Emitida", null,
                        "perfil", "Camila Silva", null,
                        5, "Región de Valparaíso", 5, "Viña del Mar", "Av. Libertad 450", null,
                        item("PA-001", "Piano Yamaha B1", 3299000, 1)));

        boletaRepository.saveAll(boletas);
        log.info("BoletasSeeder: {} boletas insertadas", boletas.size());
    }

    private DetalleBoleta item(String codigo, String nombre, int precioUnitario, int cantidad) {
        DetalleBoleta detalle = new DetalleBoleta();
        detalle.setCodigo(codigo);
        detalle.setNombre(nombre);
        detalle.setPrecioUnitario(precioUnitario);
        detalle.setCantidad(cantidad);
        detalle.setSubtotal(precioUnitario * cantidad);
        return detalle;
    }

    private Boleta boleta(String id, int folio, String fecha, String clienteRun, String clienteNombre,
                          String clienteCorreo, int subtotalNeto, int iva, int total, String metodoPago,
                          String estado, String mensajeTransaccion, String modalidad, String destinatario,
                          String telefono, Integer regionId, String regionNombre, Integer comunaId,
                          String comunaNombre, String direccion, String referencia, DetalleBoleta... items) {
        Boleta boleta = new Boleta();
        boleta.setId(id);
        boleta.setFolio(folio);
        boleta.setFecha(fecha);
        boleta.setClienteRun(clienteRun);
        boleta.setClienteNombre(clienteNombre);
        boleta.setClienteCorreo(clienteCorreo);
        boleta.setSubtotalNeto(subtotalNeto);
        boleta.setIva(iva);
        boleta.setTotal(total);
        boleta.setMetodoPago(metodoPago);
        boleta.setEstado(estado);
        boleta.setMensajeTransaccion(mensajeTransaccion);
        boleta.setModalidad(modalidad);
        boleta.setDestinatario(destinatario);
        boleta.setTelefono(telefono);
        boleta.setRegionId(regionId);
        boleta.setRegionNombre(regionNombre);
        boleta.setComunaId(comunaId);
        boleta.setComunaNombre(comunaNombre);
        boleta.setDireccion(direccion);
        boleta.setReferencia(referencia);

        for (DetalleBoleta detalle : items) {
            detalle.setBoleta(boleta);
            boleta.getItems().add(detalle);
        }
        return boleta;
    }
}
