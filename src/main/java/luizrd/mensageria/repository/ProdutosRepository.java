package luizrd.mensageria.repository;


import luizrd.mensageria.model.Produto;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ProdutosRepository extends MongoRepository<Produto, String> {

    List<Produto> findByPizzaTrue();

    List<Produto> findByPizzaFalse();

}
