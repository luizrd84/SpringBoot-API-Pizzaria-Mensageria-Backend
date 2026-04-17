package luizrd.mensageria.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Document(collection = "notafiscal")
@NoArgsConstructor
public class NotaFiscal {

    @Id @Getter @Setter
    private String id;

    @Getter @Setter @Indexed(unique = true)
    private String pedidoId;

    @Getter @Setter
    private List<ItemPedido> itens;

    @Getter @Setter
    private Date dataEmissao;

    @Getter @Setter
    private String cliente;

    @Getter @Setter
    private String tipoEntrega;

    @Getter @Setter
    private String endereco;

    @Getter @Setter
    private String telefone;

    @Getter @Setter
    private BigDecimal valorFrete;

    @Getter @Setter
    private BigDecimal valorTotal;

    @Getter @Setter
    private String status;


}
