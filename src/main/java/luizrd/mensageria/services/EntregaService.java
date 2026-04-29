package luizrd.mensageria.services;

import luizrd.mensageria.data.dto.IniciarEntregaDTO;
import luizrd.mensageria.model.Entrega;
import luizrd.mensageria.model.Pedido;
import luizrd.mensageria.model.Retirada;
import luizrd.mensageria.repository.EntregasRepository;
import luizrd.mensageria.repository.PedidosRepository;
import luizrd.mensageria.repository.RetiradasRepository;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

@Service
public class EntregaService {

    private final PedidosRepository pedidosRepository;
    private final EntregasRepository entregasRepository;
    private final RetiradasRepository retiradasRepository;

    public EntregaService(PedidosRepository pedidosRepository,
                           EntregasRepository entregasRepository, RetiradasRepository retiradasRepository) {
        this.pedidosRepository = pedidosRepository;
        this.entregasRepository = entregasRepository;
        this.retiradasRepository = retiradasRepository;
    }

    public void criarEntrega(String pedidoId, String telefone) {

        Entrega entrega = new Entrega();
        entrega.setHorarioCriacao(new Date());
        entrega.setPedidoId(pedidoId);
        entrega.setTelefone(telefone);

        entregasRepository.save(entrega);

        System.out.println("Entrega Registrada no banco de dados: " + pedidoId);

        //Status do pedido = READY-ENTREGA (Setado quando cozinha conclui o preparo)
    }

    public void iniciarEntrega(IniciarEntregaDTO iniciarEntregaDTO) {

        Optional<Pedido> optional = pedidosRepository.findById(iniciarEntregaDTO.getPedidoId());
        if (optional.isEmpty()) {
            System.out.println("Não encontrou o pedido.");
            return;
        }
        Pedido pedido = optional.get();

        Optional<Entrega> optionalEntrega = entregasRepository.findByPedidoId(iniciarEntregaDTO.getPedidoId());

        if (optionalEntrega.isEmpty()) {
            System.out.println("Entrega não encontrada");
            return;
        }
        Entrega entrega = optionalEntrega.get();

        pedido.setStatus("A-CAMINHO");

        entrega.setMotorista(iniciarEntregaDTO.getMotorista());
        entrega.setHorarioSaida(new Date());

        pedidosRepository.save(pedido);
        entregasRepository.save(entrega);

        System.out.println("Entrega iniciada registrada no banco de dados: " + iniciarEntregaDTO.getPedidoId());
    }

    public void concluirEntrega(String pedidoId) {


        Optional<Pedido> optional = pedidosRepository.findById(pedidoId);
        if (optional.isEmpty()) {
            System.out.println("Não encontrou o pedido.");
            return;
        }
        Pedido pedido = optional.get();

        Optional<Entrega> optionalEntrega = entregasRepository.findByPedidoId(pedidoId);

        if (optionalEntrega.isEmpty()) {
            System.out.println("Entrega não encontrada");
            return;
        }
        Entrega entrega = optionalEntrega.get();

        pedido.setStatus("CONCLUIDO-ENTREGA");
        entrega.setHorarioEntrega(new Date());

        pedidosRepository.save(pedido);
        entregasRepository.save(entrega);

        System.out.println("Entrega concluída registrada no banco de dados: " + pedidoId);
    }

    public void criarRetirada(String pedidoId) {

        Retirada retirada = new Retirada();

        retirada.setHorarioCriacao(new Date());
        retirada.setPedidoId(pedidoId);

        retiradasRepository.save(retirada);

        System.out.println("Retirada Registrada no banco de dados: " + pedidoId);

        //Status do pedido = READY-RETIRADA (Setado quando cozinha conclui o preparo)
    }

    public void concluirRetirada(String pedidoId) {

        Optional<Pedido> optional = pedidosRepository.findById(pedidoId);
        if (optional.isEmpty()) {
            System.out.println("Não encontrou o pedido.");
            return;
        }
        Pedido pedido = optional.get();

        Optional<Retirada> optionalRetirada = retiradasRepository.findByPedidoId(pedidoId);

        if (optionalRetirada.isEmpty()) {
            System.out.println("Retirada não encontrada");
            return;
        }
        Retirada retirada = optionalRetirada.get();

        pedido.setStatus("CONCLUIDO-RETIRADA");
        retirada.setHorarioEntrega(new Date());

        pedidosRepository.save(pedido);
        retiradasRepository.save(retirada);

        System.out.println("Retirada Concluida registrada no banco de dados: " + pedidoId);

    }



}
