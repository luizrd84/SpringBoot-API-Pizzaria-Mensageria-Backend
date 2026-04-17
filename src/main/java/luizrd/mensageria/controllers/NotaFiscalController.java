package luizrd.mensageria.controllers;
import luizrd.mensageria.model.NotaFiscal;
import luizrd.mensageria.repository.NotaFiscalRepository;
import luizrd.mensageria.repository.PedidosRepository;
import luizrd.mensageria.services.NotaFiscalProducer;
import luizrd.mensageria.services.NotaFiscalService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import luizrd.mensageria.data.dto.NotaFiscalFilasDTO;
import org.springframework.amqp.core.Message;

import java.util.Optional;


@RestController
@RequestMapping("/notas")
public class NotaFiscalController {

    private final PedidosRepository pedidosRepository;

    private final NotaFiscalProducer producer;

    private final NotaFiscalService service;

    private final RabbitTemplate rabbitTemplate;

    private final NotaFiscalRepository notaFiscalRepository;

    public NotaFiscalController(NotaFiscalProducer producer, NotaFiscalService service,
                                RabbitTemplate rabbitTemplate, PedidosRepository pedidosRepository,
                                NotaFiscalRepository notaFiscalRepository) {
        this.producer = producer;
        this.service = service;
        this.rabbitTemplate = rabbitTemplate;
        this.pedidosRepository = pedidosRepository;
        this.notaFiscalRepository = notaFiscalRepository;
    }

    @GetMapping("/buscarNotaFiscal/{pedidoId}")
    public ResponseEntity<?> buscarNotaFiscalPorPedidoId(@PathVariable String pedidoId) {

        if (pedidoId == null || pedidoId.isBlank()) {
            return ResponseEntity.badRequest().body("pedidoId inválido");
        }

        Optional<NotaFiscal> nota = notaFiscalRepository.findByPedidoId(pedidoId);

        if (nota.isPresent()) {
            return ResponseEntity.ok(nota.get());
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Nota Fiscal não encontrada");

    }



    //Monitoramento... saber os status das emissões das notas
    @GetMapping("/obterStatusFilas")
    public NotaFiscalFilasDTO obterStatusFilas() {

        return service.obterStatusFilas();
    }

    @PostMapping("/dlq/reenviarTodas")
    public String reenviarDlq() {

        int count = 0;

        while (true) {
            Message message = rabbitTemplate.receive("notas.dlq");
            if (message == null) break;
            rabbitTemplate.send("notas.exchange", "notas.key", message);
            count++;
        }
        return "Reenviadas: " + count;
    }

    //Remover itens do DLQ e salvar de alguma forma (ideal banco) - maximo 10 neste caso
    @PostMapping("/dlq/resgatarNotas")
    public String importarDLQ() {

        int count = 0;
        while (count < 10) {
            Message msg = rabbitTemplate.receive("notas.dlq");
            if (msg == null) break;


            System.out.println("Removido DLQ = " + msg);
            //Aqui deveria ser salvo no banco de dados e criar uma função para tratar
            //os dados depois. algo separado mesmo. tem que arrumar dados inválidos por exemplo.
            //NotaFiscalDTO dto = converter(msg);
            //erroRepository.save(new ErroEntity(dto)); // salva no banco

            // RETORNO:
            // Removido DLQ = (Body:'{"id":"9","conteudo":"erro"}' MessageProperties
            // [headers={__TypeId__=luizrd.mensageria.data.dto.NotaFiscalDTO},
            // contentType=application/json, contentEncoding=UTF-8, contentLength=0,
            // receivedDeliveryMode=PERSISTENT, priority=0, redelivered=false,
            // receivedExchange=notas.exchange, receivedRoutingKey=notas.dlq.key,
            // deliveryTag=2, messageCount=0])


            count++;
        }

        return "Importados: " + count;
    }



}