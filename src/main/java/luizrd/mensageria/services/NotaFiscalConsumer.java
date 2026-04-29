package luizrd.mensageria.services;
import luizrd.mensageria.config.RabbitConfig;
import luizrd.mensageria.data.dto.PedidoSimplesEventDTO;
import luizrd.mensageria.exception.ErroTemporarioException;
import luizrd.mensageria.model.*;
import luizrd.mensageria.repository.NotaFiscalRepository;
import luizrd.mensageria.repository.PedidosRepository;
import luizrd.mensageria.repository.ProdutosRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.amqp.core.Message;
import com.rabbitmq.client.Channel;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
public class NotaFiscalConsumer {

    /* LOGS:
        log.info("Mensagem para Entregador: Pedido disponivel para entregar no endereço xxx");
        log.info("Emissão de Nota Fiscal: Nota fiscal emitida pedidoId={}", pedido.getId());
        log.warn("Nota fiscal já existe pedidoId={}", pedido.getId());
        log.error("Erro ao emitir nota fiscal pedidoId={}", pedido.getId(), e);
        log.debug("Payload recebido {}", pedido); //usado durante o desenvolvimento e desabilitado depois
     */

    private final RabbitTemplate rabbitTemplate;

    private final NotaFiscalRepository notaFiscalRepository;
    private final ProdutosRepository produtosRepository;

    private final NotificacoesConsumer notificacoesConsumer;

    private final PedidosRepository pedidosRepository;

    private static final Logger log = LoggerFactory.getLogger(NotaFiscalConsumer.class);

    public NotaFiscalConsumer(RabbitTemplate rabbitTemplate, NotaFiscalRepository notaFiscalRepository,
                              ProdutosRepository produtosRepository, NotificacoesConsumer notificacoesConsumer,
                              PedidosRepository pedidosRepository) {
        this.rabbitTemplate = rabbitTemplate;
        this.notaFiscalRepository = notaFiscalRepository;
        this.produtosRepository = produtosRepository;
        this.notificacoesConsumer = notificacoesConsumer;
        this.pedidosRepository = pedidosRepository;

    }

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void consumir(Pedido pedido, Message message, Channel channel) throws Exception {


        long tag = message.getMessageProperties().getDeliveryTag();
        try {

            Optional<NotaFiscal> optional = notaFiscalRepository.findByPedidoId(pedido.getId());

            if (optional.isPresent()) {
                System.out.println("Já existe nota fiscal para o pedido.");
                channel.basicAck(tag, false);
                return;
            }
            processar(pedido);

            //channel.basicAck(tag, false); //Conferir se isso é necessário.

        } catch (ErroTemporarioException e) {
            int retry = getRetry(message);
            System.out.println("Tentativa: " + retry);

            if (retry >= 3) {
                System.out.println("Excedeu tentativas → DLQ");
                enviarDLQ(pedido);
                channel.basicAck(tag, false);
                return;
            }

            System.out.println("Erro temporário → retry");
            channel.basicReject(tag, false);

        } catch (Exception e) {
            System.out.println("Erro definitivo → DLQ");

            enviarDLQ(pedido);
            channel.basicAck(tag, false);
        }
    }

    private void processar(Pedido pedido) {

        //Seria uma simulação de erro... tem que mudar o id no banco se quiser testar
        if (pedido.getId().contains("erro")) {
            throw new ErroTemporarioException("Erro ao processar");
        }

        List<Produto> produtos = produtosRepository.findAll();
        Map<String, Produto> mapaProdutos = produtos.stream()
                .collect(Collectors.toMap(Produto::getId, p -> p));

        BigDecimal valorTotal = pedido.getValorFrete();

        for(ItemPedido itemPedido : pedido.getItens() ) {
            Produto produto = mapaProdutos.get(itemPedido.getProdutoId());

            if (produto == null) {
                throw new RuntimeException("Produto não encontrado: " + itemPedido.getProdutoId());
            }

            valorTotal = valorTotal.add(
                    produto.getValor().multiply(BigDecimal.valueOf(itemPedido.getQuantidade()))
            );
        }

        NotaFiscal nota = new NotaFiscal();
        nota.setPedidoId(pedido.getId());
        nota.setCliente(pedido.getCliente());
        nota.setEndereco(pedido.getEndereco());
        nota.setItens(pedido.getItens());
        nota.setTelefone(pedido.getTelefone());
        nota.setTipoEntrega(pedido.getTipoEntrega());
        nota.setValorFrete(pedido.getValorFrete());
        nota.setValorTotal(valorTotal);
        nota.setDataEmissao(new Date());
        nota.setStatus("EMITIDA");

        try {
            notaFiscalRepository.save(nota);

            notificacoesConsumer.processarNotificacao("Mensagem para o cliente: Nota fiscal emitida com sucesso.");
            log.info("Emissão de Nota Fiscal: Nota fiscal emitida. Pedido = {}", pedido.getId());

        } catch (Exception e) {
            log.warn("Possível duplicidade ao salvar nota fiscal pedidoId={}", pedido.getId(), e);
        }
    }

    private void enviarDLQ(Pedido pedido) {
        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE,
                RabbitConfig.DLQ_KEY,
                pedido
        );
    }

    private int getRetry(Message message) {
        Map<String, Object> headers = message.getMessageProperties().getHeaders();

        if (headers.containsKey("x-death")) {
            List<Map<String, Object>> deaths =
                    (List<Map<String, Object>>) headers.get("x-death");

            Object count = deaths.get(0).get("count");

            if (count instanceof Long) {
                return ((Long) count).intValue();
            }

            if (count instanceof Integer) {
                return (Integer) count;
            }
        }
        return 0;
    }


    //pedido.cancelado - usar kafka aqui tambem
    @KafkaListener(topics = "pedido.cancelado", groupId = "notafiscal-group")
    public void consumeCancelarNotafiscal(PedidoSimplesEventDTO event) {

        Optional<Pedido> optional = pedidosRepository.findById(event.getId());
        if (optional.isEmpty()) {
            System.out.println("Não encontrou o pedido.");
            return;
        }
        Pedido pedido = optional.get();

        Optional<NotaFiscal> optionalNotaFiscal = notaFiscalRepository.findByPedidoId(event.getId());

        if (optionalNotaFiscal.isEmpty()) {
            System.out.println("Nota fiscal ainda não foi emitida.");
            return;
        }
        NotaFiscal notaFiscal = optionalNotaFiscal.get();

        notaFiscal.setStatus("CANCELADA");
        notaFiscalRepository.save(notaFiscal);


    }

}