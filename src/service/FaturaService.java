package service;

import java.util.List;
import dao.FaturaDAO;
import lojaBebidas.models.Fatura;
import lojaBebidas.models.Venda;

public class FaturaService {

    // DAO para salvar e carregar faturas
    private FaturaDAO dao = new FaturaDAO();

    // Cria nova fatura com ID automático e registra no arquivo
    public Fatura emitirFatura(Venda v) {
        int id = dao.gerarNovoId(); // gera ID baseado no maior ID existente
        Fatura f = new Fatura(id, v); // cria fatura vinculada à venda

        List<Fatura> lista = dao.carregar();
        lista.add(f);
        dao.salvar(lista);

        return f;
    }

    // Retorna todas as faturas emitidas
    public List<Fatura> listar() {
        return dao.carregar();
    }
}
