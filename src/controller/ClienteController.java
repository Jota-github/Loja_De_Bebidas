package controller;

import java.util.List;
import lojaBebidas.models.Cliente;
import service.ClienteService;

public class ClienteController {

    private ClienteService service = new ClienteService();

    public void adicionar(Cliente c) {
        service.adicionar(c);
    }

    public void atualizar(Cliente c) {
        service.atualizar(c);
    }

    public void remover(int id) {
        service.remover(id);
    }

    public Cliente buscarPorId(int id) {
        return service.buscarPorId(id);
    }

    public List<Cliente> listar() {
        return service.listar();
    }
}
