package cl.duoc.fortepiano.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockAjusteRequest {
    @NotEmpty(message = "Debe especificar al menos un producto y su cantidad")
    private Map<String, Integer> cantidades;
}
