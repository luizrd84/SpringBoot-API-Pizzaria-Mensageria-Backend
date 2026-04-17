package luizrd.mensageria.services;

import luizrd.mensageria.data.dto.IniciarEntregaDTO;
import luizrd.mensageria.data.dto.PedidoSimplesEventDTO;
import luizrd.mensageria.model.Entrega;
import luizrd.mensageria.model.Pagamento;
import luizrd.mensageria.model.Pedido;
import luizrd.mensageria.model.Retirada;
import luizrd.mensageria.repository.EntregasRepository;
import luizrd.mensageria.repository.PagamentosRepository;
import luizrd.mensageria.repository.PedidosRepository;
import luizrd.mensageria.repository.RetiradasRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PagamentoConsumer {


    private final PedidosRepository pedidosRepository;
    private final PagamentosRepository pagamentosRepository;

    private static final Logger log = LoggerFactory.getLogger(NotificacoesConsumer.class);

    public PagamentoConsumer( PedidosRepository pedidosRepository,
                              PagamentosRepository pagamentosRepository) {
       this.pagamentosRepository = pagamentosRepository;
       this.pedidosRepository = pedidosRepository;
    }

    @KafkaListener(topics = "pedido.cancelado", groupId = "pagamento-group")
    public void consumeCancelarPagamento(PedidoSimplesEventDTO event) {

        Optional<Pedido> optional = pedidosRepository.findById(event.getId());
        if (optional.isEmpty()) {
            System.out.println("Não encontrou o pedido.");
            return;
        }
        Pedido pedido = optional.get();

        Optional<Pagamento> optionalPagamento = pagamentosRepository.findByPedidoId(event.getId());

        if (optionalPagamento.isEmpty()) {
            System.out.println("Não encontrou pagamento");
            return;
        }
        Pagamento pagamento = optionalPagamento.get();

        if(pagamento.getDataPagamento() != null) {
            log.info("Mensagem a pizzaria: Pedido cancelado, devolver o pagamento efetuado. Pedido: {}", pedido.getId() );

            pagamento.setStatus("PEDIDO-CANCELADO-DEVOLVER-PAGAMENTO");
            pagamentosRepository.save(pagamento);
        }

    }



}
