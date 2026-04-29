package luizrd.mensageria.repository;
import luizrd.mensageria.model.Notificacao;
import luizrd.mensageria.model.Pedido;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificacoesRepository extends MongoRepository<Notificacao, String>,
                                    NotificacoesRepositoryCustom{

    //NotificacaoRepositoryCustom inclui uma busca mais complexa com lista de nomes e telefones
}
