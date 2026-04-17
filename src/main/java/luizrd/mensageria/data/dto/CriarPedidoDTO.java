package luizrd.mensageria.data.dto;

import lombok.Getter;
import lombok.Setter;
import luizrd.mensageria.model.ItemPedido;

import java.math.BigDecimal;
import java.util.List;

public class CriarPedidoDTO {

    @Getter @Setter
    private String cliente;
    @Getter @Setter
    private List<ItemPedido> itens;
    @Getter @Setter
    private String entrega;
    @Getter @Setter
    private String endereco;
    @Getter @Setter
    private String telefone;
    @Getter @Setter
    private BigDecimal valorFrete;
    @Getter @Setter
    private double kmEntrega;

}

