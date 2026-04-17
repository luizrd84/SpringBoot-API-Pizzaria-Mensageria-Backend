package luizrd.mensageria.repository;
import luizrd.mensageria.model.Usuario;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface UsuarioRepository extends MongoRepository<Usuario, String>{

    //Exemplo, ver se vou precisar depois
    List<Usuario> findByUser(String user);
}
