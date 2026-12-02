package cl.duoc.fortepiano.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductoResumenDto {
    private String codigo;
    private String nombre;
    private Integer precio;
    private Integer stock;
    private Integer stockCritico;
    private Integer categoriaId;
    private String estado;
    private Boolean enOferta;
    private Integer porcentajeDescuento;
    private Integer precioOferta;
}
