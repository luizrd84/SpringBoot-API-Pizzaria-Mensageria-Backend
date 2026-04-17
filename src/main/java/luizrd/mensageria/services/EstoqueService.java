package luizrd.mensageria.services;

import luizrd.mensageria.model.ItemPedido;
import luizrd.mensageria.model.Produto;
import luizrd.mensageria.model.Sabor;
import luizrd.mensageria.repository.ProdutosRepository;
import luizrd.mensageria.repository.SaboresRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EstoqueService {

    private final ProdutosRepository produtosRepository;
    private final SaboresRepository saboresRepository;

    private static final Logger log = LoggerFactory.getLogger(EstoqueService.class);

    private final int quantidadeProdutosAcabando = 5;
    private final int quantidadeSaboresAcabando = 10;


    public EstoqueService (ProdutosRepository produtosRepository, SaboresRepository saboresRepository ) {
        this.produtosRepository = produtosRepository;
        this.saboresRepository = saboresRepository;
    }

    public void reserveItems(List<ItemPedido> items) {

        List<Produto> produtos = produtosRepository.findAll();
        Map<String, Produto> mapaProdutos = produtos.stream()
                .collect(Collectors.toMap(p -> p.getId(), p -> p));

        List<Sabor> sabores = saboresRepository.findAll();
        Map<String, Sabor> mapaSabores = sabores.stream()
                .collect(Collectors.toMap(s -> s.getId(), s -> s));

        for (ItemPedido item : items) {

            Produto produto = mapaProdutos.get(item.getProdutoId());

            if (produto == null) {
                throw new RuntimeException("Produto não encontrado");
            }

            if (produto.getPizza()) {

                //reduzir sabores
                for (String saborId : item.getSaboresId()) {
                    Sabor sabor = mapaSabores.get(saborId);

                    int novaQuantidade = sabor.getQuantidade() - item.getQuantidade();

                    if (novaQuantidade < quantidadeSaboresAcabando) {
                        log.info("Mensagem para pizzaria: Estoque do sabor {} é {} ",
                                sabor.getSabor(), novaQuantidade);
                    }
                    sabor.setQuantidade(novaQuantidade);
                }

            } else {
                //reduzir produtos
                int novaQuantidade = produto.getQuantidade() - item.getQuantidade();

                if (novaQuantidade < quantidadeProdutosAcabando) {

                    log.info("Mensagem para pizzaria: Estoque do produto {} é {} ",
                            produto.getNome(), novaQuantidade);

                }
                produto.setQuantidade(novaQuantidade);
            }
        }
        produtosRepository.saveAll(produtos);
        saboresRepository.saveAll(sabores);
    }

    public void cancelarConsumo(List<ItemPedido> itens) {

        List<Produto> produtos = produtosRepository.findAll();
        Map<String, Produto> mapaProdutos = produtos.stream()
                .collect(Collectors.toMap(p -> p.getId(), p -> p));

        List<Sabor> sabores = saboresRepository.findAll();
        Map<String, Sabor> mapaSabores = sabores.stream()
                .collect(Collectors.toMap(s -> s.getId(), s -> s));

        for (ItemPedido item : itens) {

            Produto produto = mapaProdutos.get(item.getProdutoId());

            if (produto == null) {
                throw new RuntimeException("Produto não encontrado");
            }

            if (produto.getPizza()) {

                //Retornar sabores para o estoque
                for (String saborId : item.getSaboresId()) {
                    Sabor sabor = mapaSabores.get(saborId);

                    int novaQuantidade = sabor.getQuantidade() + item.getQuantidade();

                    sabor.setQuantidade(novaQuantidade);
                }

            } else {
                //Retornar produtos para o estoque
                int novaQuantidade = produto.getQuantidade() + item.getQuantidade();

                produto.setQuantidade(novaQuantidade);
            }
        }
        produtosRepository.saveAll(produtos);
        saboresRepository.saveAll(sabores);

    }
}
