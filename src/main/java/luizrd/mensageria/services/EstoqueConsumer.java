package luizrd.mensageria.services;

import luizrd.mensageria.data.dto.PedidoCriadoEventDTO;
import luizrd.mensageria.data.dto.PedidoSimplesEventDTO;
import luizrd.mensageria.model.EstoqueEventosProcessados;
import luizrd.mensageria.model.ItemPedido;
import luizrd.mensageria.model.Pedido;
import luizrd.mensageria.repository.EstoqueEventosProcessadosRepository;
import luizrd.mensageria.repository.PedidosRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class EstoqueConsumer {

    private final EstoqueEventosProcessadosRepository eventosProcessadosRepository;
    private final EstoqueService estoqueService;
    private final PedidosRepository pedidosRepository;



    public EstoqueConsumer(EstoqueEventosProcessadosRepository repository,
                           EstoqueService estoqueService, PedidosRepository pedidosRepository) {
        this.eventosProcessadosRepository = repository;
        this.estoqueService = estoqueService;
        this.pedidosRepository = pedidosRepository;
    }

    @RetryableTopic(
            attempts = "3", // total de tentativas
            backoff = @Backoff( delay = 2000,       // 2s
                                multiplier = 2      // exponencial: 2s → 4s → 8s
            ),
            dltTopicSuffix = ".dlt"
    )
    @KafkaListener(topics = "pedido.created", groupId = "estoque-group")
    public void consume(PedidoCriadoEventDTO event) {

        // IDEMPOTÊNCIA
        Optional<EstoqueEventosProcessados> optional = eventosProcessadosRepository.findById(event.getId());

        if (optional.isPresent()) {
            String status = optional.get().getStatus();

            if (status.equals("PROCESSADO")) {
                System.out.println("Evento já processado");
                return;
            }

            if (status.equals("CANCELADO")) {
                System.out.println("Pedido já foi cancelado, ignorando");
                return;
            }
        }

        System.out.println("Processando estoque do pedido: " + event.getId());

        // força erro para teste
        if (event.getItens().isEmpty()) {
            throw new RuntimeException("Erro simulado no estoque");
        }

        estoqueService.reserveItems(event.getItens());

        eventosProcessadosRepository.save(new EstoqueEventosProcessados(event.getId(), "PROCESSADO"));
    }

    @KafkaListener(topics = "pedido.cancelado", groupId = "estoque-group")
    public void consumePedidoCancelado(PedidoSimplesEventDTO event) {
        Optional<EstoqueEventosProcessados> optionalProcessado = eventosProcessadosRepository.findById(event.getId());

        if (optionalProcessado.isPresent() &&
                optionalProcessado.get().getStatus().equals("CANCELADO")) {
            System.out.println("Cancelamento já processado");
            return;
        }

        Optional<Pedido> optional = pedidosRepository.findById(event.getId());
        if (optional.isEmpty()) {
            System.out.println("Não encontrou o pedido.");
            return;
        }
        Pedido pedido = optional.get();

        estoqueService.cancelarConsumo(pedido.getItens());

        eventosProcessadosRepository.save(
                new EstoqueEventosProcessados(event.getId(), "CANCELADO")
        );

    }




    //Se pedido cancelado, deve voltar o estoque.


}
