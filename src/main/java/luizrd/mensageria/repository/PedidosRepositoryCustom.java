package luizrd.mensageria.repository;

import luizrd.mensageria.data.dto.PedidoCookieDTO;
import luizrd.mensageria.model.Pedido;

import java.util.List;

public interface PedidosRepositoryCustom {

    List<Pedido> buscarPorIdETelefone(List<PedidoCookieDTO> lista);


}
