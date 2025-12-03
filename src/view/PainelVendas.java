package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.VendaDAO;
import lojaBebidas.models.*;
import service.*;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Tela responsável por registrar vendas e listar vendas já realizadas.
 */
public class PainelVendas extends JFrame {

    // Services responsáveis por acessar os dados
    private BebidaService bebidaService = new BebidaService();
    private ClienteService clienteService = new ClienteService();
    private VendaService vendaService = new VendaService();

    // Acesso direto ao DAO (quase não usado aqui)
    private VendaDAO dao = new VendaDAO();

    // Componentes visuais
    private JComboBox<Bebida> cbBebidas;
    private JComboBox<Cliente> cbClientes;
    private JTextField txtQtd;
    private JButton registrar;

    // Tabela de vendas
    private JTable tabelaVendas;
    private DefaultTableModel modeloVendas;

    // Formatação da data exibida
    private final DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public PainelVendas() {

        setTitle("Registrar Venda");
        setSize(700, 430);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Cor usada como “tema” da tela
        Color mint = new Color(224, 255, 238);

        // Painel principal (Borda/Layout)
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(mint);
        setContentPane(main);

        // ---------- TOPO (Formulário de registro) ----------
        JPanel topo = new JPanel(new GridLayout(2, 4, 10, 10));
        topo.setBackground(mint);

        cbClientes = new JComboBox<>();
        cbBebidas = new JComboBox<>();
        txtQtd = new JTextField();
        registrar = new JButton("Registrar");

        // Preenche os combos com nomes dos clientes e bebidas
        carregarCombos();

        // Adiciona os campos ao topo
        topo.add(new JLabel("Cliente:"));
        topo.add(cbClientes);

        topo.add(new JLabel("Bebida:"));
        topo.add(cbBebidas);

        topo.add(new JLabel("Quantidade:"));
        topo.add(txtQtd);

        topo.add(new JLabel()); // Espaço vazio
        topo.add(registrar);

        main.add(topo, BorderLayout.NORTH);

        // ---------- TABELA DE VENDAS ----------
        modeloVendas = new DefaultTableModel(
                new Object[]{"ID", "Cliente", "Data", "Total"}, 0
        ) {
            // Impede edição das células
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaVendas = new JTable(modeloVendas);
        JScrollPane scroll = new JScrollPane(tabelaVendas);
        main.add(scroll, BorderLayout.CENTER);

        // ---------- RODAPÉ (Botões extras) ----------
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.setBackground(mint);

        JButton btnVerItens = new JButton("Ver itens da venda");
        JButton btnAtualizar = new JButton("Atualizar lista");

        rodape.add(btnAtualizar);
        rodape.add(btnVerItens);

        main.add(rodape, BorderLayout.SOUTH);

        // -------- EVENTOS --------

        // Registrar nova venda
        registrar.addActionListener(e -> registrarVendaComItens());

        // Recarrega tabela
        btnAtualizar.addActionListener(e -> carregarTabelaVendas());

        // Mostra detalhes da venda selecionada
        btnVerItens.addActionListener(e -> mostrarItensVendaSelecionada());

        // Carrega vendas já registradas
        carregarTabelaVendas();

        setVisible(true);
    }

    /**
     * Carrega os clientes e bebidas nos JComboBox.
     * O toString() das classes define o texto mostrado.
     */
    private void carregarCombos() {
        cbBebidas.removeAllItems();
        for (Bebida b : bebidaService.listar())
            cbBebidas.addItem(b);

        cbClientes.removeAllItems();
        for (Cliente c : clienteService.listar())
            cbClientes.addItem(c);
    }

    /**
     * Atualiza a tabela com todas as vendas registradas.
     */
    private void carregarTabelaVendas() {
        modeloVendas.setRowCount(0); // limpa tabela

        List<Venda> vendas = vendaService.listar();

        // Adiciona cada venda como uma linha da tabela
        for (Venda v : vendas) {
            modeloVendas.addRow(new Object[]{
                    v.getId(),
                    v.getCliente().getNome(),
                    v.getData().format(df),
                    String.format("R$ %.2f", v.getTotal())
            });
        }
    }

    /**
     * Lógica de criação da venda:
     * - valida cliente, bebida e quantidade
     * - cria venda
     * - adiciona item
     * - registra venda (baixa estoque + gera fatura)
     */
    private void registrarVendaComItens() {
        try {
            Cliente c = (Cliente) cbClientes.getSelectedItem();
            Bebida b = (Bebida) cbBebidas.getSelectedItem();

            if (c == null || b == null) {
                JOptionPane.showMessageDialog(this, "Selecione cliente e bebida.");
                return;
            }

            int qtd = Integer.parseInt(txtQtd.getText().trim());
            if (qtd <= 0) {
                JOptionPane.showMessageDialog(this, "Quantidade inválida.");
                return;
            }

            // Cria uma nova venda
            Venda venda = vendaService.novaVenda(c);

            // Adiciona item à venda
            venda.adicionarItem(b, qtd);

            // Registra venda (inclui: baixar estoque, calcular total, gerar fatura)
            Fatura f = vendaService.registrarVenda(venda);

            if (f == null) {
                JOptionPane.showMessageDialog(this,
                        "Não foi possível registrar. Estoque insuficiente.",
                        "Erro",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(this,
                    "Venda registrada!\nTotal: R$ " + venda.getTotal() +
                            "\nFatura ID: " + f.getId());

            // Limpa campo
            txtQtd.setText("");

            // Atualiza combos (caso estoques mudem)
            carregarCombos();

            // Atualiza tabela
            carregarTabelaVendas();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage());
        }
    }

    /**
     * Mostra os itens detalhados da venda que está selecionada na tabela.
     */
    private void mostrarItensVendaSelecionada() {
        int linha = tabelaVendas.getSelectedRow();

        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma venda.");
            return;
        }

        int idVenda = (int) modeloVendas.getValueAt(linha, 0);

        Venda v = vendaService.buscarPorId(idVenda);

        if (v == null) {
            JOptionPane.showMessageDialog(this, "Venda não encontrada.");
            return;
        }

        // Monta o texto a ser exibido
        StringBuilder sb = new StringBuilder();
        sb.append("Venda ID: ").append(v.getId()).append("\n");
        sb.append("Cliente: ").append(v.getCliente().getNome()).append("\n");
        sb.append("Data: ").append(v.getData().format(df)).append("\n\n");
        sb.append("Itens:\n");

        for (ItemVenda it : v.getItens()) {
            sb.append(it.getBebida().getNome())
                    .append(" — qtd: ").append(it.getQuantidade())
                    .append(" — subtotal: R$ ")
                    .append(String.format("%.2f", it.getSubtotal()))
                    .append("\n");
        }

        sb.append("\nTOTAL: R$ ").append(String.format("%.2f", v.getTotal()));

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);

        JOptionPane.showMessageDialog(this, new JScrollPane(area));
    }
}
