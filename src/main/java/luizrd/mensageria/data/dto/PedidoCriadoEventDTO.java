package luizrd.mensageria.data.dto;

import lombok.Getter;
import lombok.Setter;

import luizrd.mensageria.model.ItemPedido;

import java.util.List;

public class PedidoCriadoEventDTO {

    @Getter @Setter
    private String id;
    @Getter @Setter
    private String cliente;
    @Getter @Setter
    private List<ItemPedido> itens;

}

