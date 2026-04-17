package luizrd.mensageria.services;

import luizrd.mensageria.data.dto.PedidoCriadoEventDTO;
import luizrd.mensageria.model.Pedido;
import luizrd.mensageria.repository.PedidosRepository;
import org.springframework.stereotype.Service;

@Service
public class CozinhaService {

    private final PedidosRepository repository;

    public CozinhaService(PedidosRepository repository) {
        this.repository = repository;
    }


    public void startPreparation(String orderId) {
        Pedido pedido = repository.findById(orderId).orElseThrow();

        pedido.setStatus("PREPARING");
        repository.save(pedido);



        System.out.println("Pedido em preparo: " + orderId);
    }


}
