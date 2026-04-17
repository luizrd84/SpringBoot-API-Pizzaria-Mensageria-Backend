package luizrd.mensageria.data.dto;

import lombok.Getter;
import lombok.Setter;

public class AtualizacaoQuantidadeProdutoDTO {

    @Getter @Setter
    private String produtoId;

    @Getter @Setter
    private int quantidade;

}
