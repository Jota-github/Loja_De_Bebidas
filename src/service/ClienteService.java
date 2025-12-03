package service;

import java.util.List;
import dao.ClienteDAO;
import lojaBebidas.models.Cliente;

public class ClienteService {

    // DAO responsável pela persistência dos clientes
    private ClienteDAO dao = new ClienteDAO();

    // CREATE
    public void adicionar(Cliente i) {
        List<Cliente> lista = dao.carregar();
        lista.add(i);
        dao.salvar(lista);
    }

    // READ → listar todos os clientes
    public List<Cliente> listar() {
        return dao.carregar();
    }

    // READ por ID
    public Cliente buscarPorId(int id) {
        for (Cliente c : dao.carregar()) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    // UPDATE
    public boolean atualizar(Cliente c) {
        List<Cliente> lista = dao.carregar();

        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == c.getId()) {
                lista.set(i, c);
                dao.salvar(lista);
                return true;
            }
        }
        return false;
    }

    // DELETE
    public void remover(int id) {
        List<Cliente> lista = dao.carregar();

        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == id) {
                lista.remove(i);
                i--; // evita pular elementos
            }
        }
        dao.salvar(lista);
    }

    // CREATE com ID automático
    public Cliente criarNovoCliente(Cliente c) {
        int id = dao.gerarNovoId();
        c.setId(id);

        List<Cliente> lista = dao.carregar();
        lista.add(c);
        dao.salvar(lista);

        return c;
    }
}
