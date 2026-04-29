package luizrd.mensageria.controllers;

import luizrd.mensageria.data.dto.AtualizacaoQuantidadeProdutoDTO;
import luizrd.mensageria.data.dto.AtualizacaoQuantidadeSaborDTO;

import luizrd.mensageria.data.dto.ProdutoDTO;
import luizrd.mensageria.data.dto.SaborDTO;
import luizrd.mensageria.model.Produto;
import luizrd.mensageria.model.Sabor;
import luizrd.mensageria.repository.ProdutosRepository;
import luizrd.mensageria.repository.SaboresRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/estoque")
public class EstoqueController {

    private final SaboresRepository saboresRepository;

    private final ProdutosRepository produtosRepository;


    public EstoqueController(SaboresRepository saboresRepository, ProdutosRepository produtosRepository) {
        this.produtosRepository = produtosRepository;
        this.saboresRepository = saboresRepository;
    }


    //Cadastrar Produto
    @PostMapping("/cadastrarProduto")
    public ResponseEntity<?> cadastrarProduto(@RequestBody ProdutoDTO produto) {
        if(produto.getNome() == null || produto.getNome().isEmpty()) {
            return ResponseEntity.badRequest().body("Nome do item é obrigatório");
        }
        if(produto.getPizza() == null) {
            return ResponseEntity.badRequest().body("Campo pizza não informado");
        }
        if(produto.getValor().compareTo(BigDecimal.ZERO) <= 0.0) {
            return ResponseEntity.badRequest().body("Valor não pode ser menor que 0,01");
        }
        if(produto.getQuantidade() < 0) {
            return ResponseEntity.badRequest().body("Quantidade não pode ser menor que 0");
        }
        if(produto.getPizza() && produto.getQuantidadeSabores() < 1) {
            return ResponseEntity.badRequest().body("Informar a quantidade de sabores");
        }

        //éPizza por padrão é false, então no frontend colocar false por padrão.

        //Não estou testando quantidade e imagem.

        Produto salvar = new Produto();
        salvar.setNome(produto.getNome());
        if(produto.getPizza() == true) {
            salvar.setQuantidade(1);
            salvar.setQuantidadeSabores(produto.getQuantidadeSabores());
        }
        else {
            salvar.setQuantidade(produto.getQuantidade());
        }
        salvar.setValor(produto.getValor());
        salvar.setPizza(produto.getPizza());
        salvar.setImagem(produto.getImagem());

        Produto salvo = produtosRepository.save(salvar);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    //Set quantidade Produtos em estoque
    @PostMapping("/definirQuantidadeProdutos")
    public ResponseEntity<?> definirQuantidadeProdutos(@RequestBody List<AtualizacaoQuantidadeProdutoDTO> lista) {

        if(lista.isEmpty()) {
            return ResponseEntity.badRequest().body("Dados não enviados");
        }

        for (AtualizacaoQuantidadeProdutoDTO dto : lista) {
            if (dto.getProdutoId() == null || dto.getProdutoId().isEmpty()
                    || dto.getQuantidade() < 0) {
                System.out.println("Dados inválidos." + dto.getQuantidade()
                        + " " + dto.getProdutoId());
                return ResponseEntity.badRequest().body("Dados inválidos." + dto.getQuantidade()
                + " " + dto.getProdutoId());
            }
        }

        List<Produto> produtosParaSalvar = new ArrayList<>();

        for (AtualizacaoQuantidadeProdutoDTO dto : lista ) {
            Produto produto = produtosRepository.findById(dto.getProdutoId())
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado"));

            produto.setQuantidade(dto.getQuantidade());
            produtosParaSalvar.add(produto);
        }

        produtosRepository.saveAll(produtosParaSalvar);
        return ResponseEntity.ok(Map.of("mensagem", "Produtos atualizados com sucesso"));
    }

    @GetMapping("/buscarProdutos")
    public List<Produto> buscarTodosOsProdutos() {
        return produtosRepository.findAll();
    }

    @GetMapping("/buscarProdutosPizzas")
    public List<Produto> buscarProdutosPizzas() {
        return produtosRepository.findByPizzaTrue();
    }

    @GetMapping("/buscarProdutosDemais")
    public List<Produto> buscarProdutosDemais() {
        return produtosRepository.findByPizzaFalse();
    }

    @GetMapping("/buscarProdutoPorId/{id}")
    public Optional<Produto> buscarProdutoPorId(@PathVariable String id) {
        return produtosRepository.findById(id);
    }

    //Alterar produto - precisa? posso apagar apenas...

    //Deletar Produto
    @DeleteMapping("/deletarProduto/{id}")
    public ResponseEntity<?> deletarProduto(@PathVariable String id) {
        if (!produtosRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Produto não encontrado");
        }

        produtosRepository.deleteById(id);

        return ResponseEntity.noContent().build(); // Retorna 204
    }


    //Cadastrar Sabor
    @PostMapping("/cadastrarSabor")
    public ResponseEntity<?> cadastrarSabor(@RequestBody SaborDTO sabor) {

        if (sabor.getSabor() == null || sabor.getSabor().isEmpty()) {
            return ResponseEntity.badRequest().body("Sabor é obrigatório");
        }

        if (sabor.getQuantidade() < 0 ) {
            return ResponseEntity.badRequest().body("Quantidade inválida");
        }

        Sabor salvar = new Sabor();
        salvar.setSabor(sabor.getSabor());
        salvar.setQuantidade(sabor.getQuantidade());

        Sabor salvo = saboresRepository.save(salvar);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }


    //Set quantidade Sabores em estoque
    @PostMapping("/definirQuantidadeSabores")
    public ResponseEntity<?> definirQuantidadeSabores(@RequestBody List<AtualizacaoQuantidadeSaborDTO> lista) {

        if(lista.isEmpty()) {
            return ResponseEntity.badRequest().body("Dados não enviados");
        }

        for (AtualizacaoQuantidadeSaborDTO dto : lista) {
            if (dto.getSaborId() == null || dto.getSaborId().isEmpty()
                    || dto.getQuantidade() < 0) {
                return ResponseEntity.badRequest().body("Dados inválidos.");
            }
        }

        List<Sabor> saboresParaSalvar = new ArrayList<>();

        for (AtualizacaoQuantidadeSaborDTO dto : lista ) {
            Sabor sabor = saboresRepository.findById(dto.getSaborId())
                    .orElseThrow(() -> new RuntimeException("Sabor não encontrado"));

            sabor.setQuantidade(dto.getQuantidade());
            saboresParaSalvar.add(sabor);
        }

        saboresRepository.saveAll(saboresParaSalvar);

        return ResponseEntity.ok(Map.of("mensagem", "Sabores atualizados com sucesso"));
    }

    //Deletar Sabor
    @DeleteMapping("/deletarSabor/{id}")
    public ResponseEntity<?> deletarSabor(@PathVariable String id) {
        if (!saboresRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Sabor não encontrado");
        }

        saboresRepository.deleteById(id);

        return ResponseEntity.noContent().build(); // Retorna 204
    }

    //Get Sabores
    @GetMapping("/buscarSabores")
    public List<Sabor> buscarTodosOsSabores() {
        return saboresRepository.findAll();
    }


    //Gets para criar painel
    //1 - painel mostrando tudo: as pesquisas abaixo retornam as informações necessárias...
    //produtos pizza - nome, valor, url, quandidade, pizza? - ok
    //sabores - retorna - nome e quantidade - OK
    //produtosDemais - nome, valor, url, quantidade, pizza? - ok

    // ESTOQUE - Tudo certo


}
