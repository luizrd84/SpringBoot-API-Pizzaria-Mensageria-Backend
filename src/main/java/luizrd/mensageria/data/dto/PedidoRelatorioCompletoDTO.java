package luizrd.mensageria.data.dto;

import lombok.Getter;
import lombok.Setter;
import luizrd.mensageria.model.ItemPedido;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class PedidoRelatorioCompletoDTO {

    @Getter @Setter
    private String id;
    @Getter @Setter
    private String cliente;
    @Getter @Setter
    private List<ItemPedidoDTO> itens;
    @Getter @Setter
    private String entrega;
    @Getter @Setter
    private String endereco;
    @Getter @Setter
    private String telefone;
    @Getter @Setter
    private Date dataCriacao;
    @Getter @Setter
    private String status;
    @Getter @Setter
    private BigDecimal valorFrete;

}

