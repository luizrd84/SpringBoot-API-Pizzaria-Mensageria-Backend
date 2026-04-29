package luizrd.mensageria.model;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "entrega")
@NoArgsConstructor
public class Entrega {

    @Id @Getter @Setter
    private String id;

    @NotNull @Getter @Setter @Indexed(unique = true)
    private String pedidoId;

    @Getter @Setter
    private String telefone;

    @Getter @Setter
    private String motorista;

    @Getter @Setter
    private Date horarioCriacao;

    @Getter @Setter
    private Date horarioSaida;

    @Getter @Setter
    private Date horarioEntrega;

}
