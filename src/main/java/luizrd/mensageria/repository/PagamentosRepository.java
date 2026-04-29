package luizrd.mensageria.repository;

import luizrd.mensageria.model.Pagamento;
import luizrd.mensageria.model.Pedido;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PagamentosRepository extends MongoRepository<Pagamento, String>,
        PagamentosRepositoryCustom {

    Optional<Pagamento> findByPedidoId(String pedidoId);
}
