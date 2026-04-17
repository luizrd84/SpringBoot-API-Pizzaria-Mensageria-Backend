package luizrd.mensageria.data.dto;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.math.BigDecimal;
import java.util.List;

public class ItemPedidoDTO {

    @Getter @Setter
    private String nome;

    @Getter @Setter
    private int quantidade;

    @Getter @Setter
    private List<String> sabores;

    @Getter @Setter
    private BigDecimal valor;

    @Getter @Setter
    private String imagem;

    @Getter @Setter
    private Boolean pizza;

}
