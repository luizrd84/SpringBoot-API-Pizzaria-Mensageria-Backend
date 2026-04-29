package luizrd.mensageria.repository;

import luizrd.mensageria.data.dto.BuscaPedidoIdDTO;
import luizrd.mensageria.data.dto.PedidoCookieDTO;
import luizrd.mensageria.model.Notificacao;
import luizrd.mensageria.model.Pagamento;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class PagamentosRepositoryImpl implements PagamentosRepositoryCustom{

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public List<Pagamento> buscarPorPedidoId(List<BuscaPedidoIdDTO> lista) {

        if (lista == null || lista.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> pedidoIds = lista.stream()
                .map(BuscaPedidoIdDTO::getPedidoId)
                .toList();

        Query query = new Query();
        query.addCriteria(Criteria.where("pedidoId").in(pedidoIds));

        return mongoTemplate.find(query, Pagamento.class);
    }
}
