package luizrd.mensageria.repository;

import luizrd.mensageria.data.dto.PedidoCookieDTO;
import luizrd.mensageria.model.Notificacao;
import luizrd.mensageria.model.Pedido;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class NotificacoesRepositoryImpl implements NotificacoesRepositoryCustom{

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public List<Notificacao> buscarPorIdETelefone(List<PedidoCookieDTO> lista) {

        if (lista == null || lista.isEmpty()) {
            return new ArrayList<>();
        }

        List<Criteria> criterios = new ArrayList<>();

        for (PedidoCookieDTO item : lista) {
            criterios.add(
                    new Criteria().andOperator(
                            Criteria.where("pedidoId").is(item.getId()),
                            Criteria.where("telefone").is(item.getTelefone())
                    )
            );
        }

        Query query = new Query();
        query.addCriteria(new Criteria().orOperator(criterios));

        return mongoTemplate.find(query, Notificacao.class);
    }
}
