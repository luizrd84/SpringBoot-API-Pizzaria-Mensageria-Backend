package luizrd.mensageria.model;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.Date;

@Document(collection = "pagamento")
@NoArgsConstructor
public class Pagamento {

    @Id @Getter @Setter
    private String id;

    @NotNull @Getter @Setter @Indexed(unique = true)
    private String pedidoId;

    @Getter @Setter
    private String momentoPagamento;

    @Getter @Setter
    private BigDecimal valor;

    @Getter @Setter
    private String status;

    @Getter @Setter
    private Date dataPagamento;

    @Getter @Setter
    private String formaPagamento;


}
