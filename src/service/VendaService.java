package service;

import java.time.LocalDate;
import java.util.List;

import dao.VendaDAO;
import lojaBebidas.models.Bebida;
import lojaBebidas.models.Cliente;
import lojaBebidas.models.Fatura;
import lojaBebidas.models.ItemVenda;
import lojaBebidas.models.Venda;

public class VendaService {

    private VendaDAO dao = new VendaDAO();
    private BebidaService bebidaService = new BebidaService();
    private FaturaService faturaService = new FaturaService();

    // Cria venda vazia para começar a adicionar itens
    public Venda novaVenda(Cliente c) {
        int id = dao.gerarNovoId();
        return new Venda(id, c);
    }

    // Adiciona venda à lista
    public void adicionar(Venda v) {
        List<Venda> lista = dao.carregar();
        lista.add(v);
        dao.salvar(lista);
    }

    // READ → listar todas as vendas
    public List<Venda> listar() {
        return dao.carregar();
    }

    // READ por ID
    public Venda buscarPorId(int id) {
        for (Venda v : dao.carregar()) {
            if (v.getId() == id) {
                return v;
            }
        }
        return null;
    }

    // UPDATE → Atualizar venda
    public boolean atualizar(Venda v) {
        List<Venda> lista = dao.carregar();

        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == v.getId()) {
                lista.set(i, v);
                dao.salvar(lista);
                return true;
            }
        }
        return false;
    }

    // DELETE
    public void remover(int id) {
        List<Venda> lista = dao.carregar();

        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == id) {
                lista.remove(i);
                i--;
            }
        }
        dao.salvar(lista);
    }

    // Função completa de registrar venda:
    // valida estoque, baixa estoque, salva venda e gera fatura
    public Fatura registrarVenda(Venda venda) {

        // 1 — Verificar se há estoque suficiente
        for (ItemVenda item : venda.getItens()) {
            Bebida b = item.getBebida();
            if (item.getQuantidade() > b.getEstoque()) {
                System.out.println("ERRO: Estoque insuficiente para " + b.getNome());
                return null;
            }
        }

        // 2 — Baixar estoque
        for (ItemVenda item : venda.getItens()) {
            Bebida b = item.getBebida();
            b.setEstoque(b.getEstoque() - item.getQuantidade());
            bebidaService.atualizar(b);

            if (b.getEstoque() <= b.getEstoqueMinimo()) {
                System.out.println("ALERTA: Estoque baixo de " + b.getNome());
            }
        }

        // 3 — Registrar venda no arquivo
        List<Venda> lista = dao.carregar();
        lista.add(venda);
        dao.salvar(lista);

        // 4 — Emitir fatura vinculada à venda
        return faturaService.emitirFatura(venda);
    }

    // SOMA total das vendas de um mês específico
    public double totalVendasMes(int mes, int ano) {
        double total = 0;

        for (Venda v : dao.carregar()) {
            LocalDate d = v.getData();

            if (d.getMonthValue() == mes && d.getYear() == ano) {
                total += v.getTotal();
            }
        }
        return total;
    }

    // Retorna bebida mais vendida
    public Bebida produtoMaisVendido() {
        List<Venda> vendas = dao.carregar();
        List<Bebida> bebidas = bebidaService.listar();

        Bebida maisVendida = null;
        int maiorQtde = 0;

        for (Bebida b : bebidas) {

            int total = 0;

            // soma quantidades vendidas dessa bebida em todas as vendas
            for (Venda v : vendas) {
                for (ItemVenda item : v.getItens()) {

                    if (item.getBebida().getId() == b.getId()) {
                        total += item.getQuantidade();
                    }
                }
            }

            // atualiza se for a maior quantidade encontrada
            if (total > maiorQtde) {
                maiorQtde = total;
                maisVendida = b;
            }
        }

        return maisVendida;
    }

    // Retorna bebida menos vendida
    public Bebida produtoMenosVendido() {
        List<Venda> vendas = dao.carregar();
        List<Bebida> bebidas = bebidaService.listar();

        Bebida menosVendida = null;
        int menorQtde = Integer.MAX_VALUE;

        for (Bebida b : bebidas) {

            int total = 0;

            for (Venda v : vendas) {
                for (ItemVenda item : v.getItens()) {
                    if (item.getBebida().getId() == b.getId()) {
                        total += item.getQuantidade();
                    }
                }
            }

            if (total < menorQtde) {
                menorQtde = total;
                menosVendida = b;
            }
        }

        return menosVendida;
    }
}
