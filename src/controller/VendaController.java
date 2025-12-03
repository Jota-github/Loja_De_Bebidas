package controller;

import java.util.List;
import lojaBebidas.models.Bebida;
import lojaBebidas.models.ItemVenda;
import lojaBebidas.models.Venda;
import service.BebidaService;
import service.VendaService;

public class VendaController {

    private VendaService vendaService = new VendaService();
    private BebidaService bebidaService = new BebidaService();

    public void adicionarVenda(Venda v) {
        // Atualizar estoque das bebidas vendidas
        for (ItemVenda item : v.getItens()) {
            Bebida b = bebidaService.buscarPorId(item.getBebida().getId());
            if (b != null) {
                b.setEstoque(b.getEstoque() - item.getQuantidade());
                bebidaService.atualizar(b);

                if (b.getEstoque() <= b.getEstoqueMinimo()) {
                    System.out.println("⚠ ALERTA: Estoque baixo para: " + b.getNome());
                }
            }
        }
        vendaService.adicionar(v);
    }

    public Venda buscarPorId(int id) {
        return vendaService.buscarPorId(id);
    }

    public List<Venda> listar() {
        return vendaService.listar();
    }

    public void remover(int id) {
        vendaService.remover(id);
    }

    public void atualizar(Venda v) {
        vendaService.atualizar(v);
    }

    // Consultas especiais do professor
    public double totalVendasMes(int mes, int ano) {
        return vendaService.totalVendasMes(mes, ano);
    }

    public Bebida produtoMaisVendido() {
        return vendaService.produtoMaisVendido();
    }

}
