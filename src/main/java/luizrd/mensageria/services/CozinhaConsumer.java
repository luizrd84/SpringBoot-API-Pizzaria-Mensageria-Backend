package luizrd.mensageria.services;

import luizrd.mensageria.data.dto.PedidoCriadoEventDTO;
import luizrd.mensageria.data.dto.PedidoSimplesEventDTO;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class CozinhaConsumer {

    private final CozinhaService cozinhaService;

    public CozinhaConsumer(CozinhaService cozinhaService) {
        this.cozinhaService = cozinhaService;
    }

    @KafkaListener(topics = "pedido.accepted", groupId = "cozinha-group")
    public void consume(PedidoSimplesEventDTO event) {

        cozinhaService.startPreparation(event.getId());
    }

}
