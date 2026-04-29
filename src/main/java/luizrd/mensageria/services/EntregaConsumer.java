package luizrd.mensageria.services;

import luizrd.mensageria.data.dto.IniciarEntregaDTO;
import luizrd.mensageria.data.dto.PedidoSimplesEventDTO;
import luizrd.mensageria.model.Entrega;
import luizrd.mensageria.model.Pedido;
import luizrd.mensageria.model.Retirada;
import luizrd.mensageria.repository.EntregasRepository;
import luizrd.mensageria.repository.PedidosRepository;
import luizrd.mensageria.repository.RetiradasRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class EntregaConsumer {

    private final EntregaService entregaService;
    private final PedidosRepository pedidosRepository;
    private final EntregasRepository entregasRepository;
    private final RetiradasRepository retiradasRepository;

    public EntregaConsumer(EntregaService entregaService, PedidosRepository pedidosRepository,
                           EntregasRepository entregasRepository, RetiradasRepository retiradasRepository) {
        this.entregaService = entregaService;
        this.pedidosRepository = pedidosRepository;
        this.entregasRepository = entregasRepository;
        this.retiradasRepository = retiradasRepository;
    }

    @KafkaListener(topics = "pedido.entrega.disponivel", groupId = "entrega-group")
    public void consumeEntregaDisponivel(PedidoSimplesEventDTO event) {

        Optional<Pedido> optional = pedidosRepository.findById(event.getId());
        if (optional.isEmpty()) {
            System.out.println("Não encontrou o pedido.");
            return;
        }
        Pedido pedido = optional.get();

        Optional<Entrega> optionalEntrega = entregasRepository.findByPedidoId(event.getId());

        if (optionalEntrega.isPresent()) {
            System.out.println("Entrega já registrada");
            return;
        }

        //Entrega ainda não existe, criar a entrega...
        entregaService.criarEntrega(event.getId(), pedido.getTelefone());
    }


    @KafkaListener(topics = "pedido.entrega.iniciada", groupId = "entrega-group")
    public void consumeEntregaIniciada(IniciarEntregaDTO iniciarEntregaDTO) {

        Optional<Pedido> optional = pedidosRepository.findById(iniciarEntregaDTO.getPedidoId());
        if (optional.isEmpty()) {
            System.out.println("Não encontrou o pedido.");
            return;
        }
        Pedido pedido = optional.get();

        Optional<Entrega> optionalEntrega = entregasRepository.findByPedidoId(iniciarEntregaDTO.getPedidoId());

        if (optionalEntrega.isEmpty()) {
            System.out.println("Entrega não encontrada");
            return;
        }
        Entrega entrega = optionalEntrega.get();

        if (pedido.getStatus().equals("READY-ENTREGA")) {
            entregaService.iniciarEntrega(iniciarEntregaDTO);
        } else {
            System.out.println("Status da entrega inválido.");
        }

    }

    @KafkaListener(topics = "pedido.entrega.concluida", groupId = "entrega-group")
    public void consumeEntregaConcluida(PedidoSimplesEventDTO event) {
        Optional<Pedido> optional = pedidosRepository.findById(event.getId());
        if (optional.isEmpty()) {
            System.out.println("Não encontrou o pedido.");
            return;
        }
        Pedido pedido = optional.get();

        Optional<Entrega> optionalEntrega = entregasRepository.findByPedidoId(event.getId());

        if (optionalEntrega.isEmpty()) {
            System.out.println("Entrega não encontrada");
            return;
        }
        Entrega entrega = optionalEntrega.get();

        if (pedido.getStatus().equals("A-CAMINHO")) {
            entregaService.concluirEntrega(event.getId());
        } else {
            System.out.println("Status da entrega inválido.");
        }
    }

    @KafkaListener(topics = "pedido.retirada.disponivel", groupId = "entrega-group")
    public void consumeRetiradaDisponivel(PedidoSimplesEventDTO event) {
        Optional<Pedido> optional = pedidosRepository.findById(event.getId());
        if (optional.isEmpty()) {
            System.out.println("Não encontrou o pedido.");
            return;
        }
        Pedido pedido = optional.get();

        Optional<Retirada> optionalRetirada = retiradasRepository.findByPedidoId(event.getId());

        if (optionalRetirada.isPresent()) {
            System.out.println("Retirada já registrada");
            return;
        }

        //Retirada ainda não existe, criar a retirada...
        entregaService.criarRetirada(event.getId());
    }



    @KafkaListener(topics = "pedido.retirada.concluida", groupId = "entrega-group")
    public void consumeRetiradaConcluida(PedidoSimplesEventDTO event) {
        Optional<Pedido> optional = pedidosRepository.findById(event.getId());
        if (optional.isEmpty()) {
            System.out.println("Não encontrou o pedido.");
            return;
        }
        Pedido pedido = optional.get();

        Optional<Retirada> optionalRetirada = retiradasRepository.findByPedidoId(event.getId());

        if (optionalRetirada.isEmpty()) {
            System.out.println("Retirada não encontrada");
            return;
        }
        Retirada retirada = optionalRetirada.get();

        if (pedido.getStatus().equals("READY-RETIRADA")) {
            entregaService.concluirRetirada(event.getId());
        } else {
            System.out.println("Status da retirada inválido.");
        }
    }



    @KafkaListener(topics = "pedido.cancelado", groupId = "entrega-group")
    public void consumePedidoCancelado(PedidoSimplesEventDTO event) {

        System.out.println("Avisar entregador sobre o cancelamento do pedido.");

    }

}
