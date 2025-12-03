package view;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import service.VendaService;
import service.ClienteService;
import lojaBebidas.models.*;

public class PainelRelatorios extends JFrame {

    // Serviços usados para consultas
    private VendaService vendaService = new VendaService();
    private ClienteService clienteService = new ClienteService();

    public PainelRelatorios() {

        setTitle("Relatórios");
        setSize(600, 300);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5,1,6,6));

        // Botões do menu de relatórios
        JButton btnTotalMes = new JButton("Total de vendas (mês/ano)");
        JButton btnMaisVendido = new JButton("Produto mais vendido");
        JButton btnMenosVendido = new JButton("Produto menos vendido (vendidos)");
        JButton btnMelhorCliente = new JButton("Melhor cliente (gasto total)");
        JButton btnDiaMaisVendas = new JButton("Dia com mais vendas (no mês)");

        add(btnTotalMes);
        add(btnMaisVendido);
        add(btnMenosVendido);
        add(btnMelhorCliente);
        add(btnDiaMaisVendas);

        // -------- TOTAL DE VENDAS NO MÊS --------
        btnTotalMes.addActionListener(e -> {
            try {
                int mes = Integer.parseInt(JOptionPane.showInputDialog(this, "Mês (1-12):"));
                int ano = Integer.parseInt(JOptionPane.showInputDialog(this, "Ano:"));

                double total = vendaService.totalVendasMes(mes, ano);

                JOptionPane.showMessageDialog(this, "Total vendas: R$ " + total);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Entrada inválida");
            }
        });

        // -------- PRODUTO MAIS VENDIDO --------
        btnMaisVendido.addActionListener(e -> {
            Bebida b = vendaService.produtoMaisVendido();
            if (b == null)
                JOptionPane.showMessageDialog(this, "Nenhuma venda registrada");
            else
                JOptionPane.showMessageDialog(this, "Mais vendido: " + b.getNome());
        });

        // -------- PRODUTO MENOS VENDIDO --------
        btnMenosVendido.addActionListener(e -> {
            Bebida b = vendaService.produtoMenosVendido();
            if (b == null)
                JOptionPane.showMessageDialog(this, "Nenhum produto vendido");
            else
                JOptionPane.showMessageDialog(this, "Menos vendido: " + b.getNome());
        });

        // -------- MELHOR CLIENTE --------
        btnMelhorCliente.addActionListener(e -> {
            // soma o total gasto por cliente
            Map<Integer, Double> gasto = new HashMap<>();

            for (Venda v : vendaService.listar()) {
                gasto.merge(v.getCliente().getId(), v.getTotal(), Double::sum);
            }

            if (gasto.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nenhuma venda");
                return;
            }

            // encontra o cliente com maior gasto total
            int bestId = gasto.entrySet()
                    .stream()
                    .max(Map.Entry.comparingByValue())
                    .get()
                    .getKey();

            Cliente c = clienteService.buscarPorId(bestId);

            JOptionPane.showMessageDialog(this,
                    "Melhor cliente: " + (c != null ? c.getNome() : ("ID " + bestId)));
        });

        // -------- DIA COM MAIS VENDAS --------
        btnDiaMaisVendas.addActionListener(e -> {
            try {
                int mes = Integer.parseInt(JOptionPane.showInputDialog(this, "Mês (1-12):"));
                int ano = Integer.parseInt(JOptionPane.showInputDialog(this, "Ano:"));

                Map<LocalDate, Integer> counts = new HashMap<>();

                for (Venda v : vendaService.listar()) {
                    LocalDate d = v.getData();
                    if (d.getMonthValue() == mes && d.getYear() == ano) {
                        counts.merge(d, 1, Integer::sum);
                    }
                }

                if (counts.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Nenhuma venda nesse mês");
                    return;
                }

                LocalDate best = counts.entrySet()
                        .stream()
                        .max(Map.Entry.comparingByValue())
                        .get()
                        .getKey();

                JOptionPane.showMessageDialog(this,
                        "Dia com mais vendas: " + best +
                        " (" + counts.get(best) + " vendas)");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Entrada inválida");
            }
        });

        setVisible(true);
    }
}
