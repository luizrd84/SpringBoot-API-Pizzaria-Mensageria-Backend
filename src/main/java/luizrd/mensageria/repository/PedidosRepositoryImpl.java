package luizrd.mensageria.repository;

import luizrd.mensageria.data.dto.PedidoCookieDTO;
import luizrd.mensageria.model.Pedido;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class PedidosRepositoryImpl implements PedidosRepositoryCustom{

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public List<Pedido> buscarPorIdETelefone(List<PedidoCookieDTO> lista) {

        if (lista == null || lista.isEmpty()) {
            return new ArrayList<>();
        }

        List<Criteria> criterios = new ArrayList<>();

        for (PedidoCookieDTO item : lista) {
            criterios.add(
                    new Criteria().andOperator(
                            Criteria.where("id").is(item.getId()),
                            Criteria.where("telefone").is(item.getTelefone())
                    )
            );
        }

        Query query = new Query();
        query.addCriteria(new Criteria().orOperator(criterios));

        return mongoTemplate.find(query, Pedido.class);
    }
}
