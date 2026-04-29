package luizrd.mensageria.repository;
import luizrd.mensageria.model.Pedido;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PedidosRepository
        extends MongoRepository<Pedido, String>, PedidosRepositoryCustom {

    List<Pedido> findByStatus(String status);

    Optional<Pedido> findByIdempotencyKey(String key);

    List<Pedido> findByStatusAndDataCriacaoAfter(String status, LocalDateTime data);

}
