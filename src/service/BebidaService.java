package service;

import java.util.ArrayList;
import java.util.List;
import dao.BebidaDAO;
import lojaBebidas.models.Bebida;

public class BebidaService {

    // DAO responsável pela persistência das bebidas
    private BebidaDAO dao = new BebidaDAO();

    // CREATE → Cadastrar nova bebida já criada fora
    public void cadastrar(Bebida b) {
        List<Bebida> lista = dao.carregar(); // carrega lista atual
        lista.add(b); // adiciona nova bebida
        dao.salvar(lista); // salva tudo no arquivo
    }

    // READ → retornar todas as bebidas cadastradas
    public List<Bebida> listar() {
        return dao.carregar(); // simplesmente devolve o conteúdo do arquivo
    }

    // READ → buscar bebida por ID
    public Bebida buscarPorId(int id) {
        List<Bebida> lista = dao.carregar();
        for (Bebida b : lista) {
            if (b.getId() == id) {
                return b; // achou
            }
        }
        return null; // não achou
    }

    // UPDATE → Atualiza bebida existente
    public boolean atualizar(Bebida b) {
        List<Bebida> lista = dao.carregar();

        // procura pela bebida com o mesmo ID
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == b.getId()) {
                lista.set(i, b); // substitui a bebida antiga
                dao.salvar(lista);
                return true;
            }
        }
        return false; // id não encontrado
    }

    // DELETE → Remove bebida pelo ID
    public boolean remover(int id) {
        List<Bebida> lista = dao.carregar();

        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == id) {
                lista.remove(i); // remove
                dao.salvar(lista);
                return true;
            }
        }
        return false;
    }

    // CREATE + ID automático
    public Bebida criarNovaBebida(Bebida b) {
        int id = dao.gerarNovoId(); // pega ID novo baseado no maior ID salvo
        b.setId(id);

        List<Bebida> lista = dao.carregar();
        lista.add(b);
        dao.salvar(lista);

        return b;
    }

    // Retorna apenas bebidas com estoque baixo (<= estoque mínimo)
    public List<Bebida> listarEstoqueBaixo() {
        List<Bebida> estoqueBaixo = new ArrayList<>();

        for (Bebida b : dao.carregar()) {
            if (b.getEstoque() <= b.getEstoqueMinimo()) {
                estoqueBaixo.add(b);
            }
        }

        return estoqueBaixo;
    }

    // Repor estoque de uma bebida
    public boolean repor(int id, int quantidade) {
        Bebida b = buscarPorId(id);

        if (b != null) {
            b.repor(quantidade); // método da classe Bebida
            atualizar(b); // salva no arquivo
            return true;
        }

        return false;
    }
}
