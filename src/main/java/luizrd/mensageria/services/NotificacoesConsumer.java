package luizrd.mensageria.services;

import luizrd.mensageria.data.dto.IniciarEntregaDTO;
import luizrd.mensageria.data.dto.PedidoCriadoEventDTO;
import luizrd.mensageria.data.dto.PedidoSimplesEventDTO;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Service
public class NotificacoesConsumer {

    /* LOGS:
        log.info("Mensagem para Entregador: Pedido disponivel para entregar no endereço xxx");
        log.info("Emissão de Nota Fiscal: Nota fiscal emitida pedidoId={}", pedido.getId());
        log.warn("Nota fiscal já existe pedidoId={}", pedido.getId());
        log.error("Erro ao emitir nota fiscal pedidoId={}", pedido.getId(), e);
        log.debug("Payload recebido {}", pedido); //usado durante o desenvolvimento e desabilitado depois
     */

    private static final Logger log = LoggerFactory.getLogger(NotificacoesConsumer.class);
    private final NotificacoesWebSocketService notificacoesWebSocketService;

    public NotificacoesConsumer (NotificacoesWebSocketService notificacoesWebSocketService) {
        this.notificacoesWebSocketService = notificacoesWebSocketService;
    }

    @KafkaListener(topics = "pedido.created", groupId = "notificacoes-group")
    public void consumePedidoCreated(PedidoCriadoEventDTO event) {

        //WebSocket Notificações:
        notificacoesWebSocketService.enviarNotificacao(event.getId(),
                "Pedido Criado", "O seu pedido foi criado. Aguarde confirmação.");

        try {
            processarNotificacao("Mensagem para o cliente: O seu pedido foi criado. Aguarde confirmação.");
            processarNotificacao("Mensagem para a pizzaria: Novo pedido cadastrado: " + event.getId() + ". Disponível para aceitação.");

        } catch (Exception e) {
            log.error("Erro ao processar notificação - pedido.created {}", event.getId(), e);

            // dependendo do cenário, pode ser feito:
            // 1. relançar exceção (Kafka tenta reprocessar)
            // throw e;
            // 2. ou tratar e seguir (evita loop infinito)
        }
    }


    //TESTES WEBSOCKET - fiz apenas do de cima por enquanto











    @KafkaListener(topics = "pedido.accepted", groupId = "notificacoes-group")
    public void consumePedidoAccepted(PedidoSimplesEventDTO event) {

        //WebSocket Notificações:
        notificacoesWebSocketService.enviarNotificacao(event.getId(),
                "Pedido Aceito", "O seu pedido foi aceito e está em preparação.");


        try {
            processarNotificacao("Mensagem para o cliente: O seu pedido foi aceito e está em preparação.");

        } catch (Exception e) {
            log.error("Erro ao processar notificação - pedido.accepted {}", event.getId(), e);
        }
    }

    @KafkaListener(topics = "pedido.retirada.disponivel", groupId = "notificacoes-group")
    public void consumePedidoRetiradaDisponivel(PedidoSimplesEventDTO event) {

        //WebSocket Notificações:
        notificacoesWebSocketService.enviarNotificacao(event.getId(),
                "Pedido pronto para Retirada",
                "O seu pedido ficou pronto e está disponível para retirada.");

        try {
            processarNotificacao("Mensagem para o cliente: O seu pedido ficou pronto e está disponível para retirada.");

        } catch (Exception e) {
            log.error("Erro ao processar notificação - pedido.retirada.disponivel {}", event.getId(), e);
        }
    }


    @KafkaListener(topics = "pedido.retirada.concluida", groupId = "notificacoes-group")
    public void consumePedidoRetiradaConcluida(PedidoSimplesEventDTO event) {

        //WebSocket Notificações:
        notificacoesWebSocketService.enviarNotificacao(event.getId(),
                "Pedido Finalizado",
                "Pedido finalizado com sucesso. Agradecemos a preferência.");

        try {
            processarNotificacao("Mensagem para o cliente: Pedido finalizado com sucesso. Agradecemos a preferência.");

        } catch (Exception e) {
            log.error("Erro ao processar notificação - pedido.retirada.concluida {}", event.getId(), e);
        }
    }

    @KafkaListener(topics = "pedido.entrega.disponivel", groupId = "notificacoes-group")
    public void consumePedidoEntregaDisponivel(PedidoSimplesEventDTO event) {

        try {
            processarNotificacao("Mensagem para o entregador: Pedido pronto para entrega. Pedido: " + event.getId());

        } catch (Exception e) {
            log.error("Erro ao processar notificação - pedido.entrega.disponivel {}", event.getId(), e);
        }
    }

    @KafkaListener(topics = "pedido.entrega.iniciada", groupId = "notificacoes-group")
    public void consumePedidoEntregaIniciada(IniciarEntregaDTO event) {

        //WebSocket Notificações:
        notificacoesWebSocketService.enviarNotificacao(event.getPedidoId(),
                "Pedido em rota de entrega.",
                "O preparo do seu pedido foi concluído e o entregador está a caminho do seu endereço.");

        try {
            processarNotificacao("Mensagem para o cliente: O entregador está a caminho do seu endereço.");

        } catch (Exception e) {
            log.error("Erro ao processar notificação - pedido.entrega.iniciada {}", event.getPedidoId(), e);
        }
    }

    @KafkaListener(topics = "pedido.entrega.concluida", groupId = "notificacoes-group")
    public void consumePedidoEntregaConcluida(PedidoSimplesEventDTO event) {

        //WebSocket Notificações:
        notificacoesWebSocketService.enviarNotificacao(event.getId(),
                "Entrega concluída.",
                "Pedido finalizado com sucesso. Agradecemos a preferência.");

        try {
            processarNotificacao("Mensagem para o cliente: Pedido finalizado com sucesso. Agradecemos a preferência.");

        } catch (Exception e) {
            log.error("Erro ao processar notificação - pedido.entrega.concluida {}", event.getId(), e);
        }
    }

    //Poderia colocar no service
    public void processarNotificacao(String mensagem) {

        if (mensagem == null) {
            throw new IllegalArgumentException("PedidoId não pode ser nulo");
        }

        //Substituir por envio de mensagem por email ou whatsapp por exemplo.
        log.info(mensagem);
    }

    //Outros? Nota fiscal.

    //notificar cliente (id pedido, telefone, mensagem) { ... }
    //notificar entregador
    //notificar pizzaria (caso do estoque por exemplo...)
    /*

    notafiscal - notificacao quando emitida - notificar o cliente

    cancelamento - avisar cozinha,

    estoques - websocket... ver como funciona... mas por enquanto só escolher onde gerar essas notificações
    //estoque - ??? ver comportamento... gerar alertas de produtos baixos.
    */


}
