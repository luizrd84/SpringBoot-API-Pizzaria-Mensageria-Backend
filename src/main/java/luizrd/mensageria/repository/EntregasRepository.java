package luizrd.mensageria.repository;
import luizrd.mensageria.model.Entrega;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;


public interface EntregasRepository extends MongoRepository<Entrega, String> {

    Optional<Entrega> findByPedidoId(String id);

}
