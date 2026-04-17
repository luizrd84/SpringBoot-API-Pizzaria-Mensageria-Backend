package luizrd.mensageria.controllers;
import luizrd.mensageria.model.Usuario;
import luizrd.mensageria.repository.UsuarioRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioRepository repository;

    public UsuarioController(UsuarioRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Usuario> listarTodos() {
        return repository.findAll();
    }

    @PostMapping
    public Usuario criar(@RequestBody Usuario usuario) {
        //Verificações - tem que fazer
        return repository.save(usuario);
    }

    @GetMapping("/{usuario}")
    public List<Usuario> usuariosPorNome(@PathVariable String usuario) {
        return repository.findByUser(usuario);
    }

}
