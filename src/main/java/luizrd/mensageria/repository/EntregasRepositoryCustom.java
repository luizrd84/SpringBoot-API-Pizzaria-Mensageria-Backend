package luizrd.mensageria.repository;

import luizrd.mensageria.data.dto.BuscaPedidoIdDTO;
import luizrd.mensageria.model.Entrega;
import luizrd.mensageria.model.Pagamento;

import java.util.List;

public interface EntregasRepositoryCustom {

    List<Entrega> buscarPorPedidoId(List<BuscaPedidoIdDTO> lista);


}
