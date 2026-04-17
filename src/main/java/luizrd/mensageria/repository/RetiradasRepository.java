package luizrd.mensageria.repository;
import luizrd.mensageria.model.Retirada;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;


public interface RetiradasRepository extends MongoRepository<Retirada, String> {

    Optional<Retirada> findByPedidoId(String id);

}
