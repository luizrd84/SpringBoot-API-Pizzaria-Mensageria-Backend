package luizrd.mensageria.controllers;

import luizrd.mensageria.data.dto.PedidoCookieDTO;
import luizrd.mensageria.model.Notificacao;
import luizrd.mensageria.repository.NotificacoesRepository;
import luizrd.mensageria.repository.PedidosRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/notificacoes")
public class NotificacaoController {

    //private final PedidosRepository pedidosRepository;
    private final NotificacoesRepository notificacoesRepository;


    public NotificacaoController (//PedidosRepository pedidosRepository,
                                  NotificacoesRepository notificacoesRepository) {
        //this.pedidosRepository = pedidosRepository;
        this.notificacoesRepository = notificacoesRepository;
    }



    @PostMapping("/notificacoes-cookie")
    public ResponseEntity<?> notificacoesSalvasCookie(
            @RequestBody List<PedidoCookieDTO> pedidos) {

        if (pedidos == null || pedidos.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Lista de pedidos não pode ser vazia");
        }

        List<Notificacao> resultadoBusca = notificacoesRepository.buscarPorIdETelefone(pedidos);

        if (resultadoBusca.isEmpty()) {
            resultadoBusca = new ArrayList<>();
        }

        return ResponseEntity.ok(resultadoBusca);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteNotificacao(@PathVariable String id) {

        if (!notificacoesRepository.existsById(id)) {
            return ResponseEntity
                    .status(404)
                    .body("Notificação não encontrada");
        }

        notificacoesRepository.deleteById(id);

        return ResponseEntity.ok("Notificação deletada com sucesso");
    }


    @PatchMapping("/confirmarLeitura/{id}")
    public ResponseEntity<?> confirmarLeitura(@PathVariable String id) {
        Optional<Notificacao> notificacaoOpt = notificacoesRepository.findById(id);

        if (notificacaoOpt.isEmpty()) {
            return ResponseEntity
                    .status(404)
                    .body("Notificação não encontrada");
        }

        Notificacao notificacao = notificacaoOpt.get();
        notificacao.setMensagemLida(true);

        notificacoesRepository.save(notificacao);

        return ResponseEntity.ok("Notificação marcada como lida");
    }



}
