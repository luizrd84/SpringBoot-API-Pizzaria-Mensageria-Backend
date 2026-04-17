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

    @KafkaListener(topics = "pedido.created", groupId = "notificacoes-group")
    public void consumePedidoCreated(PedidoCriadoEventDTO event) {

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

    @KafkaListener(topics = "pedido.accepted", groupId = "notificacoes-group")
    public void consumePedidoAccepted(PedidoSimplesEventDTO event) {

        try {
            processarNotificacao("Mensagem para o cliente: O seu pedido foi aceito e está em preparação.");

        } catch (Exception e) {
            log.error("Erro ao processar notificação - pedido.accepted {}", event.getId(), e);
        }
    }

    @KafkaListener(topics = "pedido.retirada.disponivel", groupId = "notificacoes-group")
    public void consumePedidoRetiradaDisponivel(PedidoSimplesEventDTO event) {

        try {
            processarNotificacao("Mensagem para o cliente: O seu pedido ficou pronto e está disponível para retirada.");

        } catch (Exception e) {
            log.error("Erro ao processar notificação - pedido.retirada.disponivel {}", event.getId(), e);
        }
    }


    @KafkaListener(topics = "pedido.retirada.concluida", groupId = "notificacoes-group")
    public void consumePedidoRetiradaConcluida(PedidoSimplesEventDTO event) {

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

        try {
            processarNotificacao("Mensagem para o cliente: O entregador está a caminho do seu endereço.");

        } catch (Exception e) {
            log.error("Erro ao processar notificação - pedido.entrega.iniciada {}", event.getPedidoId(), e);
        }
    }

    @KafkaListener(topics = "pedido.entrega.concluida", groupId = "notificacoes-group")
    public void consumePedidoEntregaConcluida(PedidoSimplesEventDTO event) {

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

    //notificar cliente (id pedido, telefone, mensagem) { ... }
    //notificar entregador
    //notificar pizzaria (caso do estoque por exemplo...)
/*
    OK - "pedido.created" - seu pedido foi criado. aguarde confirmação. - cozinha - avisar tambem.
    OK - "pedido.accepted" - seu pedido foi aceito e está em preparação.
    OK - "pedido.retirada.concluida" - agradecer pela preferencia
    OK - "pedido.retirada.disponivel" - seu pedido ficou pronto para retirada
    OK - "pedido.entrega.concluida" - agradecer pela preferencia
    OK - "pedido.entrega.iniciada" - seu pedido ficou pronto e está a caminho
    OK - "pedido.entrega.disponivel" - noticar entregador

    pagamento - concluido - notificar???  não

    notafiscal - notificacao quando emitida - notificar o cliente

    cancelamento - avisar cozinha,

    estoques - websocket... ver como funciona... mas por enquanto só escolher onde gerar essas notificações
    //estoque - ??? ver comportamento... gerar alertas de produtos baixos.
*/


}
