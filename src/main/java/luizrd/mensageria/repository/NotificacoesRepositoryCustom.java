package luizrd.mensageria.repository;

import luizrd.mensageria.data.dto.PedidoCookieDTO;
import luizrd.mensageria.model.Notificacao;
import luizrd.mensageria.model.Pedido;

import java.util.List;

public interface NotificacoesRepositoryCustom {

    List<Notificacao> buscarPorIdETelefone(List<PedidoCookieDTO> lista);


}
