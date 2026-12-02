package cl.duoc.fortepiano.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockAjusteRequest {
    private Map<String, Integer> cantidades;
}
