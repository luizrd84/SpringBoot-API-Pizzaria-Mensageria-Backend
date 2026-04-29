package luizrd.mensageria.data.dto;

import lombok.Getter;
import lombok.Setter;
import luizrd.mensageria.model.ItemPedido;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class RetornoPedidosClienteDTO {

    //vou precisar repositories:
    //pedido, sabor, produtos, entrega, pagamento

    @Getter @Setter
    private String status;

    @Getter @Setter
    private List<ItemPedidoDTO> itens;

    @Getter @Setter
    private Date dataCriacao;

    @Getter @Setter
    private String tipoEntrega;

    @Getter @Setter
    private BigDecimal valorFrete;

    //Entrega

    @Getter @Setter
    private Date horarioEntrega;

    //Pagamento

    @Getter @Setter
    private BigDecimal valor;

    @Getter @Setter
    private String statusPagamento;



}
