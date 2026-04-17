package luizrd.mensageria.controllers;

import luizrd.mensageria.data.dto.IniciarEntregaDTO;
import luizrd.mensageria.data.dto.PedidoSimplesEventDTO;
import luizrd.mensageria.model.Pedido;
import luizrd.mensageria.repository.PedidosRepository;
import luizrd.mensageria.services.EntregaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/entrega")
public class EntregaController {

    private final PedidosRepository repository;

    private final EntregaService entregaService;

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public EntregaController(PedidosRepository repository,
                            KafkaTemplate<String, Object> kafkaTemplate,
                             EntregaService entregaService) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.entregaService = entregaService;

    }


    @PostMapping("/iniciarEntrega")
    public ResponseEntity<?> iniciarEntrega(@RequestBody IniciarEntregaDTO iniciarEntregaDTO) {

        if(iniciarEntregaDTO.getPedidoId() == null || iniciarEntregaDTO.getPedidoId().isEmpty()) {
            return ResponseEntity.badRequest().body("Id do pedido é obrigatório");
        }
        Pedido pedido = repository.findById(iniciarEntregaDTO.getPedidoId()).orElseThrow();//isso não é muito bom...

        if(iniciarEntregaDTO.getMotorista() == null || iniciarEntregaDTO.getMotorista().isEmpty()) {
            return ResponseEntity.badRequest().body("Nome do motorista é obrigatório");
        }

        // validação importante
        if (!"READY-ENTREGA".equals(pedido.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A entrega não pode ser iniciada, pois seu status atual é: "
                    + pedido.getStatus());
        }

        kafkaTemplate.send("pedido.entrega.iniciada", iniciarEntregaDTO );

        return ResponseEntity.status(HttpStatus.CREATED).body(iniciarEntregaDTO);
    }

    @PostMapping("/{pedidoId}/concluirEntrega")
    public void concluirEntrega(@PathVariable String pedidoId) {

        Pedido pedido = repository.findById(pedidoId).orElseThrow();//isso não é muito bom...

        // validação importante
        if (!"A-CAMINHO".equals(pedido.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A entrega não pode ser finalizada, pois seu status atual é: "
                    + pedido.getStatus());
        }

        PedidoSimplesEventDTO entregaAceitaEvent = new PedidoSimplesEventDTO();
        entregaAceitaEvent.setId(pedido.getId());

        kafkaTemplate.send("pedido.entrega.concluida", entregaAceitaEvent );
    }


    //registrar retirada
    @PostMapping("/{pedidoId}/registrarRetirada")
    public void registrarRetirada(@PathVariable String pedidoId) {

        Pedido pedido = repository.findById(pedidoId).orElseThrow();//isso não é muito bom...

        // validação importante
        if (!"READY-RETIRADA".equals(pedido.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A retirada não pode ser concluída, pois seu status atual é: "
                    + pedido.getStatus());
        }

        PedidoSimplesEventDTO entregaAceitaEvent = new PedidoSimplesEventDTO();
        entregaAceitaEvent.setId(pedido.getId());

        kafkaTemplate.send("pedido.retirada.concluida", entregaAceitaEvent );
    }




}
