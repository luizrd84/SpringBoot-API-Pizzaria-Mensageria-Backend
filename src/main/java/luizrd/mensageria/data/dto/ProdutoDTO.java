package luizrd.mensageria.data.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

public class ProdutoDTO {

    @Getter @Setter
    private String nome;

    @Getter @Setter
    private BigDecimal valor;

    @Getter @Setter
    private String imagem;

    @Getter @Setter
    private int quantidade;

    @Getter @Setter
    private Boolean pizza;

    @Getter @Setter
    private int quantidadeSabores;



}
