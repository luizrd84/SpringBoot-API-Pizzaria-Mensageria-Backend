package luizrd.mensageria.controllers;

import luizrd.mensageria.data.dto.BuscaPedidoIdDTO;
import luizrd.mensageria.data.dto.CriarPagamentoDTO;
import luizrd.mensageria.data.dto.PedidoCookieDTO;
import luizrd.mensageria.model.*;
import luizrd.mensageria.repository.PagamentosRepository;
import luizrd.mensageria.repository.PedidosRepository;
import luizrd.mensageria.repository.ProdutosRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/pagamento")
public class PagamentoController {

    private final PagamentosRepository pagamentosRepository;
    private final PedidosRepository pedidosRepository;
    private final ProdutosRepository produtosRepository;

    public PagamentoController(PagamentosRepository pagamentosRepository,
                               PedidosRepository pedidosRepository, ProdutosRepository produtosRepository) {
        this.pagamentosRepository = pagamentosRepository;
        this.pedidosRepository = pedidosRepository;
        this.produtosRepository = produtosRepository;
    }

    //criarPagamento - quando avança do pedido para a opção de pagamentos, cria ele.
    @PostMapping("/criarPagamento")
    public ResponseEntity<?> criarPagamento(@RequestBody CriarPagamentoDTO criarPagamentoDTO) {

        Optional<Pagamento> existente = pagamentosRepository.findByPedidoId(criarPagamentoDTO.getPedidoId());

        if (existente.isPresent()) {
            System.out.println("Pagamento para o pedido já cadastrado.");
            return ResponseEntity.ok(existente.get());
        }

        if (criarPagamentoDTO.getPedidoId() == null || criarPagamentoDTO.getPedidoId().isEmpty()) {
            return ResponseEntity.badRequest().body("PedidoId é obrigatório.");
        }

        Optional<Pedido> buscaPedido = pedidosRepository.findById(criarPagamentoDTO.getPedidoId());

        if (buscaPedido.isEmpty()) {
            return ResponseEntity.badRequest().body("Pedido não encontrado.");
        }
        Pedido pedido = buscaPedido.get();

        List<Produto> produtos = produtosRepository.findAll();
        Map<String, Produto> mapaProdutos = produtos.stream()
                .collect(Collectors.toMap(Produto::getId, p -> p));

        BigDecimal valorTotal = pedido.getValorFrete();

        for(ItemPedido itemPedido : pedido.getItens() ) {
            Produto produto = mapaProdutos.get(itemPedido.getProdutoId());

            valorTotal = valorTotal.add(
                    itemPedido.getValor().multiply(BigDecimal.valueOf(itemPedido.getQuantidade()))
            );
        }

        Pagamento salvar = new Pagamento();
        salvar.setPedidoId(criarPagamentoDTO.getPedidoId());
        salvar.setStatus("PENDENTE");
        salvar.setValor(valorTotal);

        Pagamento salvo = pagamentosRepository.save(salvar);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);

    }

    //carregarPagamento - mesmo que acabado de criar, devo chamar ele para ter certeza dos dados
    @GetMapping("/buscarPagamento/{pedidoId}")
    public ResponseEntity<?> buscarPagamentoPorPedidoId(@PathVariable String pedidoId) {

        if (pedidoId == null || pedidoId.isBlank()) {
            return ResponseEntity.badRequest().body("pedidoId inválido");
        }

        Optional<Pagamento> pagamento = pagamentosRepository.findByPedidoId(pedidoId);

        if (pagamento.isPresent()) {
            return ResponseEntity.ok(pagamento.get());
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Pagamento não encontrado");

    }


    //enviar pagamento pix
    @PatchMapping("/enviarPagamentoPix/{id}")
    public ResponseEntity<?> enviarPagamentoPix(@RequestBody CriarPagamentoDTO criarPagamentoDTO,
                                                @PathVariable String id) {

        Optional<Pagamento> buscarPagamento = pagamentosRepository.findByPedidoId(criarPagamentoDTO.getPedidoId());

        if (buscarPagamento.isEmpty()) {
            return ResponseEntity.badRequest().body("Pagamento não encontrado.");
        }

        Pagamento pagamento = buscarPagamento.get();

        if (!"PENDENTE".equals(pagamento.getStatus())) {
            return ResponseEntity.badRequest().body("Status do pedido inválido.");
        }

        if (criarPagamentoDTO.getPedidoId() == null || criarPagamentoDTO.getPedidoId().isBlank()) {
            return ResponseEntity.badRequest().body("pedidoId inválido");
        }

        if (!"PAGAMENTO-RETIRADA".equals(criarPagamentoDTO.getMomentoPagamento()) &&
                !"PAGAMENTO-ANTECIPADO".equals(criarPagamentoDTO.getMomentoPagamento())) {
            return ResponseEntity.badRequest().body("Momento do pagamento inválido");
        }

        if (!"PIX".equals(criarPagamentoDTO.getFormaPagamento())) {
            return ResponseEntity.badRequest().body("Forma de pagamento inválida.");
        }

        BigDecimal valorDTO = criarPagamentoDTO.getValor().setScale(2, RoundingMode.HALF_UP);
        BigDecimal valorBD = pagamento.getValor().setScale(2, RoundingMode.HALF_UP);

        if (valorDTO.compareTo(valorBD) == 0) {
        //if(criarPagamentoDTO.getValor().equals(pagamento.getValor())) {
            pagamento.setDataPagamento(new Date());
            pagamento.setFormaPagamento(criarPagamentoDTO.getFormaPagamento());
            pagamento.setMomentoPagamento(criarPagamentoDTO.getMomentoPagamento());
            pagamento.setStatus("PAGO");

            pagamentosRepository.save(pagamento);

            return ResponseEntity.ok(pagamento);
        } else {
            return ResponseEntity.badRequest().body("Valor do Pagamento não confere.");
        }

    }


    //enviar pagamento cartao de crédito
    @PatchMapping("/enviarPagamentoCartao/{id}")
    public ResponseEntity<?> enviarPagamentoCartao(@RequestBody CriarPagamentoDTO criarPagamentoDTO,
                                                   @PathVariable String id) {

        Optional<Pagamento> buscarPagamento = pagamentosRepository.findByPedidoId(criarPagamentoDTO.getPedidoId());

        if (buscarPagamento.isEmpty()) {
            return ResponseEntity.badRequest().body("Pagamento não encontrado.");
        }
        Pagamento pagamento = buscarPagamento.get();

        if (!"PENDENTE".equals(pagamento.getStatus())) {
            return ResponseEntity.badRequest().body("Status do pedido inválido.");
        }

        if (criarPagamentoDTO.getPedidoId() == null || criarPagamentoDTO.getPedidoId().isBlank()) {
            return ResponseEntity.badRequest().body("pedidoId inválido");
        }

        if (!"PAGAMENTO-RETIRADA".equals(criarPagamentoDTO.getMomentoPagamento()) &&
                !"PAGAMENTO-ANTECIPADO".equals(criarPagamentoDTO.getMomentoPagamento())) {
            return ResponseEntity.badRequest().body("Momento do pagamento inválido");
        }

        if (!"CARTAO-CREDITO".equals(criarPagamentoDTO.getFormaPagamento())) {
            return ResponseEntity.badRequest().body("Forma de pagamento inválida.");
        }

        BigDecimal valorDTO = criarPagamentoDTO.getValor().setScale(2, RoundingMode.HALF_UP);
        BigDecimal valorBD = pagamento.getValor().setScale(2, RoundingMode.HALF_UP);

        if (valorDTO.compareTo(valorBD) == 0) {
        //if(criarPagamentoDTO.getValor().equals(pagamento.getValor())) {
            pagamento.setDataPagamento(new Date());
            pagamento.setFormaPagamento(criarPagamentoDTO.getFormaPagamento());
            pagamento.setMomentoPagamento(criarPagamentoDTO.getMomentoPagamento());
            pagamento.setStatus("PAGO");

            pagamentosRepository.save(pagamento);

            return ResponseEntity.ok(pagamento);
        } else {
            return ResponseEntity.badRequest().body("Valor do Pagamento não confere.");
        }
    }

    //enviar pagamento cartao de débito
    @PatchMapping("/enviarPagamentoCartaoDebito/{id}")
    public ResponseEntity<?> enviarPagamentoCartaoDebito(@RequestBody CriarPagamentoDTO criarPagamentoDTO,
                                                   @PathVariable String id) {

        Optional<Pagamento> buscarPagamento = pagamentosRepository.findByPedidoId(criarPagamentoDTO.getPedidoId());

        if (buscarPagamento.isEmpty()) {
            return ResponseEntity.badRequest().body("Pagamento não encontrado.");
        }
        Pagamento pagamento = buscarPagamento.get();

        if (!"PENDENTE".equals(pagamento.getStatus())) {
            return ResponseEntity.badRequest().body("Status do pedido inválido.");
        }

        if (criarPagamentoDTO.getPedidoId() == null || criarPagamentoDTO.getPedidoId().isBlank()) {
            return ResponseEntity.badRequest().body("pedidoId inválido");
        }

        if (!"PAGAMENTO-RETIRADA".equals(criarPagamentoDTO.getMomentoPagamento()) &&
                !"PAGAMENTO-ANTECIPADO".equals(criarPagamentoDTO.getMomentoPagamento())) {
            return ResponseEntity.badRequest().body("Momento do pagamento inválido");
        }

        if (!"CARTAO-DEBITO".equals(criarPagamentoDTO.getFormaPagamento())) {
            return ResponseEntity.badRequest().body("Forma de pagamento inválida.");
        }

        BigDecimal valorDTO = criarPagamentoDTO.getValor().setScale(2, RoundingMode.HALF_UP);
        BigDecimal valorBD = pagamento.getValor().setScale(2, RoundingMode.HALF_UP);

        if (valorDTO.compareTo(valorBD) == 0) {
            //if(criarPagamentoDTO.getValor().equals(pagamento.getValor())) {
            pagamento.setDataPagamento(new Date());
            pagamento.setFormaPagamento(criarPagamentoDTO.getFormaPagamento());
            pagamento.setMomentoPagamento(criarPagamentoDTO.getMomentoPagamento());
            pagamento.setStatus("PAGO");

            pagamentosRepository.save(pagamento);

            return ResponseEntity.ok(pagamento);
        } else {
            return ResponseEntity.badRequest().body("Valor do Pagamento não confere.");
        }
    }

    //enviar pagamento em Dinheiro
    @PatchMapping("/enviarPagamentoDinheiro/{id}")
    public ResponseEntity<?> enviarPagamentoDinheiro(@RequestBody CriarPagamentoDTO criarPagamentoDTO,
                                                   @PathVariable String id) {

        Optional<Pagamento> buscarPagamento = pagamentosRepository.findByPedidoId(criarPagamentoDTO.getPedidoId());

        if (buscarPagamento.isEmpty()) {
            return ResponseEntity.badRequest().body("Pagamento não encontrado.");
        }
        Pagamento pagamento = buscarPagamento.get();

        if (!"PENDENTE".equals(pagamento.getStatus())) {
            return ResponseEntity.badRequest().body("Status do pedido inválido.");
        }

        if (criarPagamentoDTO.getPedidoId() == null || criarPagamentoDTO.getPedidoId().isBlank()) {
            return ResponseEntity.badRequest().body("pedidoId inválido");
        }

        if (!"PAGAMENTO-RETIRADA".equals(criarPagamentoDTO.getMomentoPagamento()) &&
                !"PAGAMENTO-ANTECIPADO".equals(criarPagamentoDTO.getMomentoPagamento())) {
            return ResponseEntity.badRequest().body("Momento do pagamento inválido");
        }

        if (!"DINHEIRO".equals(criarPagamentoDTO.getFormaPagamento())) {
            return ResponseEntity.badRequest().body("Forma de pagamento inválida.");
        }

        BigDecimal valorDTO = criarPagamentoDTO.getValor().setScale(2, RoundingMode.HALF_UP);
        BigDecimal valorBD = pagamento.getValor().setScale(2, RoundingMode.HALF_UP);

        if (valorDTO.compareTo(valorBD) == 0) {
            //if(criarPagamentoDTO.getValor().equals(pagamento.getValor())) {
            pagamento.setDataPagamento(new Date());
            pagamento.setFormaPagamento(criarPagamentoDTO.getFormaPagamento());
            pagamento.setMomentoPagamento(criarPagamentoDTO.getMomentoPagamento());
            pagamento.setStatus("PAGO");

            pagamentosRepository.save(pagamento);

            return ResponseEntity.ok(pagamento);
        } else {
            return ResponseEntity.badRequest().body("Valor do Pagamento não confere.");
        }
    }

    //informar pagamento na retirada
    @PatchMapping("/informarPagamentoRetirada/{id}")
    public ResponseEntity<?> informarPagamentoRetirada(@RequestBody CriarPagamentoDTO criarPagamentoDTO,
                                                       @PathVariable String id) {

        Optional<Pagamento> buscarPagamento = pagamentosRepository.findByPedidoId(criarPagamentoDTO.getPedidoId());

        if (buscarPagamento.isEmpty()) {
            return ResponseEntity.badRequest().body("Pagamento não encontrado.");
        }
        Pagamento pagamento = buscarPagamento.get();

        if (!"PENDENTE".equals(pagamento.getStatus())) {
            return ResponseEntity.badRequest().body("Status do pedido inválido.");
        }

        if (criarPagamentoDTO.getPedidoId() == null || criarPagamentoDTO.getPedidoId().isBlank()) {
            return ResponseEntity.badRequest().body("pedidoId inválido");
        }

        if (!"PAGAMENTO-RETIRADA".equals(criarPagamentoDTO.getMomentoPagamento())) {
            return ResponseEntity.badRequest().body("Momento do pagamento inválido");
        }

        BigDecimal valorDTO = criarPagamentoDTO.getValor().setScale(2, RoundingMode.HALF_UP);
        BigDecimal valorBD = pagamento.getValor().setScale(2, RoundingMode.HALF_UP);




        if (valorDTO.compareTo(valorBD) == 0) {
            pagamento.setFormaPagamento(criarPagamentoDTO.getFormaPagamento());
            pagamento.setMomentoPagamento(criarPagamentoDTO.getMomentoPagamento());

            pagamentosRepository.save(pagamento);

            return ResponseEntity.ok(pagamento);
        } else {
            return ResponseEntity.badRequest().body("Valor do Pagamento não confere.");
        }

    }


    @PostMapping("/buscaListaPagamentos")
    public ResponseEntity<?> buscaListaPagamentos(
            @RequestBody List<BuscaPedidoIdDTO> argumentosBusca) {

        if (argumentosBusca == null || argumentosBusca.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Lista de pedidos não pode ser vazia");
        }

        List<Pagamento> resultadoBusca = pagamentosRepository.buscarPorPedidoId(argumentosBusca);

        if (resultadoBusca.isEmpty()) {
            resultadoBusca = new ArrayList<>();
        }

        return ResponseEntity.ok(resultadoBusca);
    }


}
