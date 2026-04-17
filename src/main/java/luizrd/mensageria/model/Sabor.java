package luizrd.mensageria.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "sabor")
@NoArgsConstructor
public class Sabor {

        @Id  @Getter   @Setter
        private String id;

        @Getter @Setter
        private String sabor;

        @Getter @Setter
        private int quantidade;
}
