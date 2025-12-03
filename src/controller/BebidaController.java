package controller;

import java.util.List;
import lojaBebidas.models.Bebida;
import service.BebidaService;

public class BebidaController {

    private BebidaService service = new BebidaService();

    public void cadastrar(Bebida b) {
        service.cadastrar(b);
    }

    public void atualizar(Bebida b) {
        service.atualizar(b);
    }

    public void remover(int id) {
        service.remover(id);
    }

    public Bebida buscarPorId(int id) {
        return service.buscarPorId(id);
    }

    public List<Bebida> listar() {
        return service.listar();
    }

    // Operações especiais
    public List<Bebida> listarEstoqueBaixo() {
        return service.listarEstoqueBaixo();
    }
}
