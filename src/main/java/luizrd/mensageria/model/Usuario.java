package luizrd.mensageria.model;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.Data;

@Document(collection = "usuarios")
@NoArgsConstructor
public class Usuario {

    @Id @Getter @Setter
    private String id;

    @Getter @Setter
    private String user;

    @Getter @Setter
    private String password;

}
