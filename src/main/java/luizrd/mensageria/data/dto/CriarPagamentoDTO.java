package luizrd.mensageria.data.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

public class CriarPagamentoDTO {

    @NotNull @Getter @Setter
    private String pedidoId;

    @Getter @Setter
    private String momentoPagamento;

    @Getter @Setter
    private BigDecimal valor;

    @Getter @Setter
    private String formaPagamento;

}
