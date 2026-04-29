package luizrd.mensageria.controllers;

import com.mongodb.DuplicateKeyException;
import luizrd.mensageria.data.dto.*;
import luizrd.mensageria.model.*;
import luizrd.mensageria.repository.*;
import luizrd.mensageria.services.NotaFiscalProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidosRepository repository;
    private final ProdutosRepository produtosRepository;
    private final SaboresRepository saboresRepository;
    private final NotaFiscalProducer notaFiscalProducer;
    private final EntregasRepository entregasRepository;
    private final PagamentosRepository pagamentosRepository;

    private final KafkaTemplate<String, Object> kafkaTemplate;



    public PedidoController(PedidosRepository repository,
                            KafkaTemplate<String, Object> kafkaTemplate,
                            ProdutosRepository produtosRepository,
                            SaboresRepository saboresRepository,
                            NotaFiscalProducer notaFiscalProducer,
                            PagamentosRepository pagamentosRepository,
                            EntregasRepository entregasRepository) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.produtosRepository = produtosRepository;
        this.saboresRepository = saboresRepository;
        this.notaFiscalProducer = notaFiscalProducer;
        this.entregasRepository = entregasRepository;
        this.pagamentosRepository = pagamentosRepository;
    }


    @PostMapping("/novopedido")
    public ResponseEntity<?> criarPedido(@RequestBody CriarPedidoDTO dto,
                              @RequestHeader("Idempotency-Key") String key
    ) {
        if (key == null || key.isBlank()) {
            //throw new RuntimeException("Idempotency-Key obrigatória");
            return ResponseEntity.badRequest().body("Idempotency-Key obrigatória");
        }

        Optional<Pedido> existente = repository.findByIdempotencyKey(key);

        if (existente.isPresent()) {
            System.out.println("Key já cadastrada.");
            return ResponseEntity.ok(existente.get());
        }

        //Verificar campos preenchidos
        if(dto.getCliente() == null || dto.getCliente().isEmpty()) {
            return ResponseEntity.badRequest().body("Cliente inválido.");
        }

        if(dto.getTelefone() == null || dto.getTelefone().isEmpty()) {
            return ResponseEntity.badRequest().body("Telefone inválido.");
        }
        String entrega = dto.getEntrega(); //Aceita apenas "endereco" e "retirada"
        if (!"endereco".equals(entrega) && !"retirada".equals(entrega)) {
            return ResponseEntity.badRequest().body("Tipo de entrega inválido.");
        }

        Pedido pedido = new Pedido();

        if(entrega.equals("endereco")) {
            if(dto.getEndereco() == null || dto.getEndereco().isEmpty()) {
                return ResponseEntity.badRequest().body("Endereço inválido.");
            }

            if (dto.getKmEntrega() <= 0 || dto.getValorFrete().compareTo(BigDecimal.ZERO) <=0) {
                return ResponseEntity.badRequest().body("Distancia e/ou Frete inválidos.");
            }
            pedido.setKmEntrega(dto.getKmEntrega());
            pedido.setValorFrete(dto.getValorFrete());
        } else {
            pedido.setEndereco("Não informado");
            pedido.setKmEntrega(0.0);
            pedido.setValorFrete(BigDecimal.ZERO);
        }
        if(dto.getItens() == null) {
            return ResponseEntity.badRequest().body("Lista de itens vazia.");
        }

        //Verifica se produtos e sabores são válidos
        List<Produto> produtos = produtosRepository.findAll();
        Map<String, Produto> mapaProdutos = produtos.stream()
                .collect(Collectors.toMap(Produto::getId, p -> p));
        List<Sabor> sabores = saboresRepository.findAll();
        Map<String, Sabor> mapaSabores = sabores.stream()
                .collect(Collectors.toMap(Sabor::getId, s -> s));

        for (ItemPedido item : dto.getItens()) {
            Produto produto = mapaProdutos.get(item.getProdutoId());

            if (produto == null) {
                return ResponseEntity.badRequest().body("Produto não encontrado");
            }

            if (Boolean.TRUE.equals(produto.getPizza())) {
                if (item.getSaboresId() == null || item.getSaboresId().isEmpty()) {
                    return ResponseEntity.badRequest().body("Pizza precisa ter sabores");
                }
                for (String sabor : item.getSaboresId()) {
                    if (!mapaSabores.containsKey(sabor)) {
                        return ResponseEntity.badRequest().body("Sabor inválido");
                    }
                }
            }
            item.setValor(produto.getValor());
        }


        pedido.setCliente(dto.getCliente());
        pedido.setItens(dto.getItens());
        pedido.setStatus("PENDING");
        pedido.setIdempotencyKey(key);
        pedido.setTipoEntrega(dto.getEntrega());
        pedido.setEndereco(dto.getEndereco());
        pedido.setDataCriacao(new Date());
        pedido.setTelefone((dto.getTelefone()));

        try {
            Pedido salvo = repository.save(pedido);

            // evento Kafka só depois de salvar com sucesso
            PedidoCriadoEventDTO event = new PedidoCriadoEventDTO();
            event.setId(salvo.getId());
            event.setCliente(salvo.getCliente());
            event.setItens(salvo.getItens());

            System.out.println("Informações para criar pedido enviadas pelo usuário");

            kafkaTemplate.send("pedido.created", event);

            return ResponseEntity.status(HttpStatus.CREATED).body(salvo);

        } catch (DuplicateKeyException e) {
            System.out.println("Pedido duplicado detectado para key: " + key);
            Pedido existentePedido = repository.findByIdempotencyKey(key).orElseThrow();
            return ResponseEntity.ok(existentePedido);
        }
    }
    //"pedido.created" -> atualizar estoque, notificação,

    @PostMapping("/{id}/aceitarPedido")
    public void aceitarPedido(@PathVariable String id) {

        Pedido pedido = repository.findById(id).orElseThrow();

        // validação importante
        if (!"PENDING".equals(pedido.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "O pedido não pode ser aceito pois seu status atual é: "
                    + pedido.getStatus());
        }

        pedido.setStatus("ACCEPTED");
        repository.save(pedido);

        PedidoSimplesEventDTO pedidoAceitoEvent = new PedidoSimplesEventDTO();
        pedidoAceitoEvent.setId(pedido.getId());

        kafkaTemplate.send("pedido.accepted", pedidoAceitoEvent );
    }
    //"pedido.accepted" -> notificação usuario,

    @PostMapping("/{id}/concluirPreparo")
    public void concluirPreparo(@PathVariable String id) {

        Pedido pedido = repository.findById(id).orElseThrow();

        // validação importante
        if (!"PREPARING".equals(pedido.getStatus())) {
            throw new RuntimeException("Pedido ainda não foi aceito");
        }

        if(Objects.equals(pedido.getTipoEntrega(), "endereco")) {
            pedido.setStatus("READY-ENTREGA");
            repository.save(pedido);

            PedidoSimplesEventDTO pedidoFinalizadoEvent = new PedidoSimplesEventDTO();
            pedidoFinalizadoEvent.setId(pedido.getId());

            kafkaTemplate.send("pedido.entrega.disponivel", pedidoFinalizadoEvent);
        } else if (Objects.equals(pedido.getTipoEntrega(), "retirada")) {
            pedido.setStatus("READY-RETIRADA");
            repository.save(pedido);

            PedidoSimplesEventDTO pedidoFinalizadoEvent = new PedidoSimplesEventDTO();
            pedidoFinalizadoEvent.setId(pedido.getId());

            kafkaTemplate.send("pedido.retirada.disponivel", pedidoFinalizadoEvent);
        } else {
            System.out.println("Tipo de entrega inválido");
        }

        //Pede para emitir a nota fiscal
        notaFiscalProducer.enviar(pedido);

    }
    //"pedido.ready" - notificação, verificar se é entrega,
    //


    @PostMapping("/cancelarPedido/{id}")
    public void cancelarPedido(@PathVariable String id) {

        Pedido pedido = repository.findById(id).orElseThrow();

        pedido.setStatus("PEDIDO-CANCELADO");
        repository.save(pedido);

        PedidoSimplesEventDTO pedidoCanceladoEvent = new PedidoSimplesEventDTO();
        pedidoCanceladoEvent.setId(pedido.getId());

        kafkaTemplate.send("pedido.cancelado", pedidoCanceladoEvent);

    }




    @GetMapping("/pendentesAceitacao")
    public ResponseEntity<?> listarPendentesAceitacao() {

        List<Pedido> listaPendentesAceitacao = repository.findByStatus("PENDING");

        /*
        if (listaPendentesAceitacao.isEmpty()) {
            return ResponseEntity.badRequest().body("Não há pedidos pendentes de aceitação.");
        }*/

        List<Produto> produtos = produtosRepository.findAll();
        Map<String, Produto> mapaProdutos = produtos.stream()
                .collect(Collectors.toMap(Produto::getId, p -> p));
        List<Sabor> sabores = saboresRepository.findAll();
        Map<String, Sabor> mapaSabores = sabores.stream()
                .collect(Collectors.toMap(Sabor::getId, s -> s));

        List<PedidoRelatorioCompletoDTO> resultado = new ArrayList<>();

        for(Pedido pedido : listaPendentesAceitacao) {

            Optional<PedidoRelatorioCompletoDTO> pedidoCompleto = preencherPedidoCompleto(
                    pedido.getId(), mapaProdutos, mapaSabores
            );
            if(!pedidoCompleto.isEmpty()) {
                resultado.add(pedidoCompleto.get());
            }
        }
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/pendentesCozinha")
    public ResponseEntity<?> listarPendentesCozinha() {

        List<Pedido> listaPendentesCozinha = repository.findByStatus("PREPARING");

        /*if (listaPendentesCozinha.isEmpty()) {
            return ResponseEntity.badRequest().body("Não há pedidos pendentes na cozinha.");
        }*/

        List<Produto> produtos = produtosRepository.findAll();
        Map<String, Produto> mapaProdutos = produtos.stream()
                .collect(Collectors.toMap(Produto::getId, p -> p));
        List<Sabor> sabores = saboresRepository.findAll();
        Map<String, Sabor> mapaSabores = sabores.stream()
                .collect(Collectors.toMap(Sabor::getId, s -> s));

        List<PedidoRelatorioCompletoDTO> resultado = new ArrayList<>();

        for(Pedido pedido : listaPendentesCozinha) {

            Optional<PedidoRelatorioCompletoDTO> pedidoCompleto = preencherPedidoCompleto(
                    pedido.getId(), mapaProdutos, mapaSabores
            );
            if(!pedidoCompleto.isEmpty()) {
                resultado.add(pedidoCompleto.get());
            }
        }
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/pendentesRetirada")
    public ResponseEntity<?> listarPendentesRetirada() {

        List<Pedido> listaPendentesRetirada = repository.findByStatus("READY-RETIRADA");

        /*if (listaPendentesRetirada.isEmpty()) {
            return ResponseEntity.badRequest().body("Não há pedidos pendentes para retirada.");
        }*/

        List<Produto> produtos = produtosRepository.findAll();
        Map<String, Produto> mapaProdutos = produtos.stream()
                .collect(Collectors.toMap(Produto::getId, p -> p));
        List<Sabor> sabores = saboresRepository.findAll();
        Map<String, Sabor> mapaSabores = sabores.stream()
                .collect(Collectors.toMap(Sabor::getId, s -> s));

        List<PedidoRelatorioCompletoDTO> resultado = new ArrayList<>();

        for(Pedido pedido : listaPendentesRetirada) {

            Optional<PedidoRelatorioCompletoDTO> pedidoCompleto = preencherPedidoCompleto(
                    pedido.getId(), mapaProdutos, mapaSabores
            );
            if(!pedidoCompleto.isEmpty()) {
                resultado.add(pedidoCompleto.get());
            }
        }
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/pendentesEntrega")
    public ResponseEntity<?> listarPendentesEntrega() {

        List<Pedido> listaPendentesEntrega = repository.findByStatus("READY-ENTREGA");

        /*if (listaPendentesEntrega.isEmpty()) {
            return ResponseEntity.badRequest().body("Não há pedidos pendentes de entrega.");
        }*/

        List<Produto> produtos = produtosRepository.findAll();
        Map<String, Produto> mapaProdutos = produtos.stream()
                .collect(Collectors.toMap(Produto::getId, p -> p));
        List<Sabor> sabores = saboresRepository.findAll();
        Map<String, Sabor> mapaSabores = sabores.stream()
                .collect(Collectors.toMap(Sabor::getId, s -> s));

        List<PedidoRelatorioCompletoDTO> resultado = new ArrayList<>();

        for(Pedido pedido : listaPendentesEntrega) {

            Optional<PedidoRelatorioCompletoDTO> pedidoCompleto = preencherPedidoCompleto(
                    pedido.getId(), mapaProdutos, mapaSabores
            );
            if(!pedidoCompleto.isEmpty()) {
                resultado.add(pedidoCompleto.get());
            }
        }
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/entregasACaminho")
    public ResponseEntity<?> listarEntregasACaminho() {

        List<Pedido> listaEntregasACaminho = repository.findByStatus("A-CAMINHO");

        /*if (listaEntregasACaminho.isEmpty()) {
            return ResponseEntity.badRequest().body("Não há pedidos de entrega à caminho.");
        }*/

        List<Produto> produtos = produtosRepository.findAll();
        Map<String, Produto> mapaProdutos = produtos.stream()
                .collect(Collectors.toMap(Produto::getId, p -> p));
        List<Sabor> sabores = saboresRepository.findAll();
        Map<String, Sabor> mapaSabores = sabores.stream()
                .collect(Collectors.toMap(Sabor::getId, s -> s));

        List<PedidoRelatorioCompletoDTO> resultado = new ArrayList<>();

        for(Pedido pedido : listaEntregasACaminho) {

            Optional<PedidoRelatorioCompletoDTO> pedidoCompleto = preencherPedidoCompleto(
                    pedido.getId(), mapaProdutos, mapaSabores
            );
            if(!pedidoCompleto.isEmpty()) {
                resultado.add(pedidoCompleto.get());
            }
        }
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/concluidosEntrega7Dias")
    public ResponseEntity<?> listarConcluidosEntrega7Dias() {

        LocalDateTime seteDiasAtras = LocalDate.now().minusDays(7).atStartOfDay();

        List<Pedido> listaPedidosConcluidosEntrega = repository.findByStatusAndDataCriacaoAfter(
                "CONCLUIDO-ENTREGA", seteDiasAtras);

        /*if (listaPedidosConcluidosEntrega.isEmpty()) {
            return ResponseEntity.badRequest().body("Não há registros de pedidos entregues e concluídos nos últimos 7 dias.");
        }*/

        List<Produto> produtos = produtosRepository.findAll();
        Map<String, Produto> mapaProdutos = produtos.stream()
                .collect(Collectors.toMap(Produto::getId, p -> p));
        List<Sabor> sabores = saboresRepository.findAll();
        Map<String, Sabor> mapaSabores = sabores.stream()
                .collect(Collectors.toMap(Sabor::getId, s -> s));

        List<PedidoRelatorioCompletoDTO> resultado = new ArrayList<>();

        for(Pedido pedido : listaPedidosConcluidosEntrega) {

            Optional<PedidoRelatorioCompletoDTO> pedidoCompleto = preencherPedidoCompleto(
                    pedido.getId(), mapaProdutos, mapaSabores
            );
            if(!pedidoCompleto.isEmpty()) {
                resultado.add(pedidoCompleto.get());
            }
        }
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/concluidosEntregaHoje")
    public ResponseEntity<?> listarConcluidosEntregaHoje() {

        LocalDateTime hoje = LocalDate.now().atStartOfDay();

        List<Pedido> listaPedidosConcluidosEntrega = repository.findByStatusAndDataCriacaoAfter(
                "CONCLUIDO-ENTREGA", hoje);

        /*if (listaPedidosConcluidosEntrega.isEmpty()) {
            return ResponseEntity.badRequest().body("Não há registros de pedidos entregues e concluídos neste data.");
        }*/

        List<Produto> produtos = produtosRepository.findAll();
        Map<String, Produto> mapaProdutos = produtos.stream()
                .collect(Collectors.toMap(Produto::getId, p -> p));
        List<Sabor> sabores = saboresRepository.findAll();
        Map<String, Sabor> mapaSabores = sabores.stream()
                .collect(Collectors.toMap(Sabor::getId, s -> s));

        List<PedidoRelatorioCompletoDTO> resultado = new ArrayList<>();

        for(Pedido pedido : listaPedidosConcluidosEntrega) {

            Optional<PedidoRelatorioCompletoDTO> pedidoCompleto = preencherPedidoCompleto(
                    pedido.getId(), mapaProdutos, mapaSabores
            );
            if(!pedidoCompleto.isEmpty()) {
                resultado.add(pedidoCompleto.get());
            }
        }
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/cancelados")
    public ResponseEntity<?> listarCanceladosHoje() {

        LocalDateTime hoje = LocalDate.now().atStartOfDay();

        List<Pedido> listaPedidosConcluidosEntrega = repository.findByStatusAndDataCriacaoAfter(
                "PEDIDO-CANCELADO", hoje);

        List<Produto> produtos = produtosRepository.findAll();
        Map<String, Produto> mapaProdutos = produtos.stream()
                .collect(Collectors.toMap(Produto::getId, p -> p));
        List<Sabor> sabores = saboresRepository.findAll();
        Map<String, Sabor> mapaSabores = sabores.stream()
                .collect(Collectors.toMap(Sabor::getId, s -> s));

        List<PedidoRelatorioCompletoDTO> resultado = new ArrayList<>();

        for(Pedido pedido : listaPedidosConcluidosEntrega) {

            Optional<PedidoRelatorioCompletoDTO> pedidoCompleto = preencherPedidoCompleto(
                    pedido.getId(), mapaProdutos, mapaSabores
            );
            if(!pedidoCompleto.isEmpty()) {
                resultado.add(pedidoCompleto.get());
            }
        }
        return ResponseEntity.ok(resultado);
    }


    @GetMapping("/concluidosRetirada7Dias")
    public ResponseEntity<?> listarConcluidosRetirada7Dias() {

        LocalDateTime seteDiasAtras = LocalDate.now().minusDays(7).atStartOfDay();

        List<Pedido> listaPedidosConcluidosEntrega = repository.findByStatusAndDataCriacaoAfter(
                "CONCLUIDO-RETIRADA", seteDiasAtras);

        /*if (listaPedidosConcluidosEntrega.isEmpty()) {
            return ResponseEntity.badRequest().body("Não há registros de pedidos retirados e concluídos nos últimos 7 dias.");
        }*/

        List<Produto> produtos = produtosRepository.findAll();
        Map<String, Produto> mapaProdutos = produtos.stream()
                .collect(Collectors.toMap(Produto::getId, p -> p));
        List<Sabor> sabores = saboresRepository.findAll();
        Map<String, Sabor> mapaSabores = sabores.stream()
                .collect(Collectors.toMap(Sabor::getId, s -> s));

        List<PedidoRelatorioCompletoDTO> resultado = new ArrayList<>();

        for(Pedido pedido : listaPedidosConcluidosEntrega) {

            Optional<PedidoRelatorioCompletoDTO> pedidoCompleto = preencherPedidoCompleto(
                    pedido.getId(), mapaProdutos, mapaSabores
            );
            if(!pedidoCompleto.isEmpty()) {
                resultado.add(pedidoCompleto.get());
            }
        }
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/concluidosRetiradaHoje")
    public ResponseEntity<?> listarConcluidosRetiradaHoje() {

        LocalDateTime hoje = LocalDate.now().atStartOfDay();

        List<Pedido> listaPedidosConcluidosEntrega = repository.findByStatusAndDataCriacaoAfter(
                "CONCLUIDO-RETIRADA", hoje);

        /*if (listaPedidosConcluidosEntrega.isEmpty()) {
            return ResponseEntity.badRequest().body("Não há registros de pedidos retirados e concluídos neste data.");
        }*/

        List<Produto> produtos = produtosRepository.findAll();
        Map<String, Produto> mapaProdutos = produtos.stream()
                .collect(Collectors.toMap(Produto::getId, p -> p));
        List<Sabor> sabores = saboresRepository.findAll();
        Map<String, Sabor> mapaSabores = sabores.stream()
                .collect(Collectors.toMap(Sabor::getId, s -> s));

        List<PedidoRelatorioCompletoDTO> resultado = new ArrayList<>();

        for(Pedido pedido : listaPedidosConcluidosEntrega) {

            Optional<PedidoRelatorioCompletoDTO> pedidoCompleto = preencherPedidoCompleto(
                    pedido.getId(), mapaProdutos, mapaSabores
            );
            if(!pedidoCompleto.isEmpty()) {
                resultado.add(pedidoCompleto.get());
            }
        }
        return ResponseEntity.ok(resultado);
    }


    //Optional = evitar null e caso ocorrer não travar tudo.
    private Optional<PedidoRelatorioCompletoDTO> preencherPedidoCompleto(
            String id, Map<String, Produto> mapaProdutos, Map<String, Sabor> mapaSabores
    ) {
        Optional<Pedido> pedidoOpt = repository.findById(id);

        if (pedidoOpt.isEmpty()) {
            return Optional.empty();
        }
        Pedido pedido = pedidoOpt.get();

        PedidoRelatorioCompletoDTO result = new PedidoRelatorioCompletoDTO();

        result.setId(pedido.getId());
        result.setValorFrete(pedido.getValorFrete());
        result.setStatus(pedido.getStatus());
        result.setCliente(pedido.getCliente());
        result.setEntrega(pedido.getTipoEntrega());
        result.setEndereco(pedido.getEndereco());
        result.setTelefone(pedido.getTelefone());
        result.setDataCriacao(pedido.getDataCriacao());
        if (pedido.getItens() != null && !pedido.getItens().isEmpty()) {
            List<ItemPedidoDTO> itensDTO = new ArrayList<>();

            for (ItemPedido item : pedido.getItens()) {
                Produto produto = mapaProdutos.get(item.getProdutoId());
                if (produto != null) {

                    ItemPedidoDTO itemDTO = new ItemPedidoDTO();
                    itemDTO.setNome(produto.getNome());
                    itemDTO.setQuantidade(item.getQuantidade());
                    itemDTO.setImagem(produto.getImagem());
                    itemDTO.setPizza(produto.getPizza());
                    itemDTO.setValor(produto.getValor());

                    if(Boolean.TRUE.equals(produto.getPizza())) {
                        List<String> saboresRes = new ArrayList<>();

                        if (item.getSaboresId() != null && !item.getSaboresId().isEmpty()) {
                            for (String sabor : item.getSaboresId()) {
                                Sabor saborMapa = mapaSabores.get(sabor);
                                if (saborMapa != null) {
                                    saboresRes.add(saborMapa.getSabor());
                                }
                            }
                            itemDTO.setSabores(saboresRes);
                        }
                    }
                    itensDTO.add(itemDTO);
                }
                else {
                    System.out.println("Produto não encontrado.");
                    return Optional.empty();
                }
            }
            result.setItens(itensDTO);
        }
        return Optional.of(result);
    }


    @PostMapping("/meus-pedidos-cookie")
    public ResponseEntity<?> meusPedidosSalvosCookie(
            @RequestBody List<PedidoCookieDTO> pedidos) {

        if (pedidos == null || pedidos.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Lista de pedidos não pode ser vazia");
        }

        List<Pedido> resultadoBusca = repository.buscarPorIdETelefone(pedidos);

        if (resultadoBusca.isEmpty()) {
           /* return ResponseEntity
                    .status(404)
                    .body("Nenhum pedido encontrado");*/
            return ResponseEntity.ok(resultadoBusca);
        }

        //Verifica se produtos e sabores são válidos
        List<Produto> produtos = produtosRepository.findAll();
        Map<String, Produto> mapaProdutos = produtos.stream()
               .collect(Collectors.toMap(Produto::getId, p -> p));

        List<Sabor> sabores = saboresRepository.findAll();
        Map<String, Sabor> mapaSabores = sabores.stream()
                .collect(Collectors.toMap(Sabor::getId, s -> s));



        List<RetornoPedidosClienteDTO> pedidosRetorno = new ArrayList<>();

        for (Pedido pedido: resultadoBusca) {

            RetornoPedidosClienteDTO retornoPedido = new RetornoPedidosClienteDTO();

            retornoPedido.setTipoEntrega(pedido.getTipoEntrega());
            retornoPedido.setStatus(pedido.getStatus());
            retornoPedido.setDataCriacao(pedido.getDataCriacao());
            retornoPedido.setValorFrete(pedido.getValorFrete());

            //entrega
            Optional<Entrega> entrega = entregasRepository.findByPedidoId(pedido.getId());
            if (entrega.isPresent()) {
                retornoPedido.setHorarioEntrega(entrega.get().getHorarioEntrega());
            }

            //pagamento
            Optional<Pagamento> pagamento = pagamentosRepository.findByPedidoId(pedido.getId());
            if (pagamento.isPresent()) {
                retornoPedido.setStatusPagamento(pagamento.get().getStatus());
                retornoPedido.setValor(pagamento.get().getValor());
            }

            List<ItemPedidoDTO> itensDTO = new ArrayList<>();
            for(ItemPedido item : pedido.getItens()) {

                ItemPedidoDTO itemDTO = new ItemPedidoDTO();

                itemDTO.setValor(item.getValor());
                itemDTO.setQuantidade(item.getQuantidade());

                Produto produto = mapaProdutos.get(item.getProdutoId());

                //Sabores
                if(produto.getPizza()) {

                    List<String> saboresNomes = new ArrayList<>();
                    for(String saborId : item.getSaboresId()) {
                        Sabor sabor = mapaSabores.get(saborId);
                        if (sabor != null) {
                            saboresNomes.add(sabor.getSabor());
                        } else {
                            saboresNomes.add("Sabor não encontrado no banco de dados");
                        }
                    }
                    itemDTO.setSabores(saboresNomes);

                }
                itemDTO.setPizza(produto.getPizza());
                itemDTO.setNome(produto.getNome());
                itemDTO.setImagem(produto.getImagem());

                itensDTO.add(itemDTO);
            }

            retornoPedido.setItens(itensDTO);

            pedidosRetorno.add(retornoPedido);
        }

        return ResponseEntity.ok(pedidosRetorno);
    }

}


