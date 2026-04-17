package luizrd.mensageria.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.List;

@Document(collection = "produtos")
@NoArgsConstructor
public class Produto {

    @Id @Getter @Setter
    private String id;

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

    //descrição- não vou colocar, mas quantidade sabores permitida vou precisar

}