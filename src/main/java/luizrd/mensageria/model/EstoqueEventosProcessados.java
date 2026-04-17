package luizrd.mensageria.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "estoqueEventosProcessados")
public class EstoqueEventosProcessados {

    @Getter @Setter
    private String id;

    @Getter @Setter
    private String status;

    public EstoqueEventosProcessados(String id, String status) {
        this.status = status;
        this.id = id;
    }

}
