package luizrd.mensageria.model;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Document(collection = "itensPedido")
@NoArgsConstructor
public class ItemPedido {

    @NotNull @Getter @Setter
    private String produtoId;

    @Getter @Setter
    private int quantidade;

    @Getter @Setter
    private BigDecimal valor;

    @Getter @Setter
    private List<String> saboresId;


}