package luizrd.mensageria.repository;

import luizrd.mensageria.data.dto.BuscaPedidoIdDTO;
import luizrd.mensageria.model.Pagamento;

import java.util.List;

public interface PagamentosRepositoryCustom {

    List<Pagamento> buscarPorPedidoId(List<BuscaPedidoIdDTO> lista);


}
