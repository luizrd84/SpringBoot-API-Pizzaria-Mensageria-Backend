package luizrd.mensageria.services;

import luizrd.mensageria.data.dto.SaborDTO;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class ExemploNotificacaoWebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public ExemploNotificacaoWebSocketService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void notificarStatusPedido(String pedidoId, String status) {

        SaborDTO saborDTO = new SaborDTO();
        saborDTO.setQuantidade(1);
        saborDTO.setSabor(status);

        messagingTemplate.convertAndSend(
                "/topic/pedidos",
                saborDTO
        );
    }



}
