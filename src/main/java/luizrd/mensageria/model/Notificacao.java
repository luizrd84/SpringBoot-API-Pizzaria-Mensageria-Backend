package luizrd.mensageria.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Date;

@Document(collection = "notificacao")
@NoArgsConstructor
public class Notificacao {

    @Id @Getter @Setter
    private String id;

    @Getter @Setter
    private String pedidoId;

    @Getter @Setter
    private String telefone;

    @Getter @Setter
    private String titulo;

    @Getter @Setter
    private String mensagem;

    @Getter @Setter
    private Boolean mensagemLida;

    @Getter @Setter
    private Date horario;

}
