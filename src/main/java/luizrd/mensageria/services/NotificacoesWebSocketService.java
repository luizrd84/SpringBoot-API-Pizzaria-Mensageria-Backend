package luizrd.mensageria.services;

import luizrd.mensageria.data.dto.SaborDTO;
import luizrd.mensageria.model.Notificacao;
import luizrd.mensageria.model.Pedido;
import luizrd.mensageria.repository.NotificacoesRepository;
import luizrd.mensageria.repository.PedidosRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

import java.util.Date;
import java.util.Optional;

@Service
public class NotificacoesWebSocketService {

    private final SimpMessagingTemplate messagingTemplate;
    private final PedidosRepository pedidosRepository;
    private final NotificacoesRepository notificacoesRepository;

    public NotificacoesWebSocketService(SimpMessagingTemplate messagingTemplate,
                                        PedidosRepository pedidosRepository,
                                        NotificacoesRepository notificacoesRepository) {
        this.messagingTemplate = messagingTemplate;
        this.pedidosRepository = pedidosRepository;
        this.notificacoesRepository = notificacoesRepository;
    }

    public void enviarNotificacao(String pedidoId, String titulo, String mensagem) {

        Optional<Pedido> pedidoOpt = pedidosRepository.findById(pedidoId);

        if (pedidoOpt.isEmpty()) {
            System.out.println("Pedido não encontrado.");
            return;
        }
        Pedido pedido = pedidoOpt.get();

        Notificacao notificacao = new Notificacao();

        notificacao.setHorario(new Date());
        notificacao.setTelefone(pedido.getTelefone());
        notificacao.setMensagem(mensagem);
        notificacao.setMensagemLida(false);
        notificacao.setPedidoId(pedidoId);
        notificacao.setTitulo(titulo);

        Notificacao salva = notificacoesRepository.save(notificacao);

        System.out.println("Enviando notificacao pedidoid = " + pedidoId);

        //Aguardar para que o frontend se cadastre no topic com o pedidoId
        CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(3000);

                messagingTemplate.convertAndSend(
                        "/topic/pedidos/" + pedidoId,
                        salva
                );


            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });


    }



}
