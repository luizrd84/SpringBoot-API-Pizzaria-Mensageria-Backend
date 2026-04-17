package luizrd.mensageria.services;
import luizrd.mensageria.config.RabbitConfig;
import luizrd.mensageria.model.Pedido;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotaFiscalProducer {

    private final RabbitTemplate rabbitTemplate;

    public NotaFiscalProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;

        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            if (!ack) {
                System.out.println("Falha ao enviar Nota fiscal: " + cause);
            }
        });
    }

    public void enviar(Pedido pedido) {

        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE,
                RabbitConfig.ROUTING_KEY,
                pedido,
                message -> {
                    message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    message.getMessageProperties().setCorrelationId(pedido.getId());
                    return message;
                }
        );

        System.out.println("Enviado solicitação para gerar nota fiscal do pedido: " + pedido.getId());
    }


}
