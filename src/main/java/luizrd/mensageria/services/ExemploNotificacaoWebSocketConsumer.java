package luizrd.mensageria.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ExemploNotificacaoWebSocketConsumer {

    private final ExemploNotificacaoWebSocketService exemploNotificacaoWebSocketService;
    private static final Logger log = LoggerFactory.getLogger(ExemploNotificacaoWebSocketConsumer.class);

    public ExemploNotificacaoWebSocketConsumer(ExemploNotificacaoWebSocketService exemploNotificacaoWebSocketService) {
        this.exemploNotificacaoWebSocketService = exemploNotificacaoWebSocketService;
    }

    public void avisarFrontEnd() {
        log.info("Nota fiscal emitida pedidoId={}", "idExemplo");

        exemploNotificacaoWebSocketService.notificarStatusPedido(
                "idExemplo",
                "NOTA_FISCAL_EMITIDA"
        );

    }




}
