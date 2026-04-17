package luizrd.mensageria.services;

import luizrd.mensageria.data.dto.PedidoCriadoEventDTO;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class EstoqueDLTConsumer {

    @KafkaListener(
            topics = "pedido.created.dlt",
            groupId = "estoque-dlt-group"
    )
    public void handleDLT(PedidoCriadoEventDTO event) {

        System.err.println("FALHA DEFINITIVA NO ESTOQUE");
        System.err.println("Evento: " + event.getId());

        // aqui você pode:
        // - salvar no MongoDB
        // - criar painel admin
        // - enviar alerta

        // - tendo salvo no banco, possivel recuperar dados para enviar novamente corrigindo os erros
        // - Para isso, desenvolver outra parte nova mesmo. não depender do kakfa para corrigir...


    }
}