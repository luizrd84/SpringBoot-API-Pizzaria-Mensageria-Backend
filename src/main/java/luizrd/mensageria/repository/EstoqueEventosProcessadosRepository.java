package luizrd.mensageria.repository;
import luizrd.mensageria.model.Entrega;
import luizrd.mensageria.model.EstoqueEventosProcessados;
import org.springframework.data.mongodb.repository.MongoRepository;


public interface EstoqueEventosProcessadosRepository
        extends MongoRepository<EstoqueEventosProcessados, String> {

}
