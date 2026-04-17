package luizrd.mensageria.model;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "entrega")
@NoArgsConstructor
public class Retirada {

    @Id @Getter @Setter
    private String id;

    @NotNull @Getter @Setter
    private String pedidoId;

    @Getter @Setter
    private Date horarioCriacao;

    @Getter @Setter
    private Date horarioEntrega;

}
