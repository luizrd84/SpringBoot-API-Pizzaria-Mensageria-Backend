package luizrd.mensageria.repository;
import luizrd.mensageria.model.NotaFiscal;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface NotaFiscalRepository
        extends MongoRepository<NotaFiscal, String>{

    Optional<NotaFiscal> findByPedidoId(String pedidoId);


}
