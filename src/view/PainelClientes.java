package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import lojaBebidas.models.Cliente;
import service.ClienteService;

public class PainelClientes extends JFrame {

    // Serviço responsável pelo CRUD de clientes
    private ClienteService service = new ClienteService();

    private JTable tabela;
    private DefaultTableModel modelo;

    private JTextField txtNome, txtCpf, txtTel;

    public PainelClientes() {

        // Configurações básicas da janela
        setTitle("Gerenciar Clientes");
        setSize(600, 350);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Modelo da tabela (colunas)
        modelo = new DefaultTableModel(new Object[]{"ID", "Nome", "CPF", "Telefone"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; } // impede edição direta
        };
        tabela = new JTable(modelo);

        // Carrega os dados existentes no arquivo
        atualizarTabela();

        // ---------- FORMULÁRIO ----------
        JPanel form = new JPanel(new GridLayout(2, 4, 6, 6));
        txtNome = new JTextField();
        txtCpf = new JTextField();
        txtTel = new JTextField();

        form.add(new JLabel("Nome:")); form.add(txtNome);
        form.add(new JLabel("CPF:")); form.add(txtCpf);
        form.add(new JLabel("Telefone:")); form.add(txtTel);

        // ---------- BOTÕES ----------
        JPanel botoes = new JPanel();
        JButton btnSalvar = new JButton("Salvar (Novo)");
        JButton btnEditar = new JButton("Editar (selecionado)");
        JButton btnRemover = new JButton("Remover (selecionado)");

        botoes.add(btnSalvar);
        botoes.add(btnEditar);
        botoes.add(btnRemover);

        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(form, BorderLayout.NORTH);
        add(botoes, BorderLayout.SOUTH);

        // ---------- EVENTOS ----------
        btnSalvar.addActionListener(e -> criarCliente());
        btnRemover.addActionListener(e -> removerSelecionado());
        btnEditar.addActionListener(e -> editarSelecionado());

        // Duplo clique na tabela carrega o item no formulário
        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) loadSelectedIntoForm();
            }
        });

        setVisible(true);
    }

    // Cria um novo cliente
    private void criarCliente() {
        try {
            Cliente c = new Cliente();
            c.setNome(txtNome.getText());
            c.setCpf(txtCpf.getText());
            c.setTelefone(txtTel.getText());

            // gera ID automaticamente
            service.criarNovoCliente(c);

            // adiciona à lista e salva no arquivo
            service.adicionar(c);

            atualizarTabela();
            limpar();

            JOptionPane.showMessageDialog(this, "Cliente salvo!");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + ex.getMessage());
        }
    }

    // Carrega os dados do item selecionado no formulário
    private void loadSelectedIntoForm() {
        int r = tabela.getSelectedRow();
        if (r < 0) return;

        int id = (int) modelo.getValueAt(r, 0);

        Cliente c = service.buscarPorId(id);

        if (c == null) return;

        txtNome.setText(c.getNome());
        txtCpf.setText(c.getCpf());
        txtTel.setText(c.getTelefone());
    }

    // Atualiza o cliente existente
    private void editarSelecionado() {
        int r = tabela.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Selecione");
            return;
        }

        int id = (int) modelo.getValueAt(r, 0);
        Cliente c = service.buscarPorId(id);

        if (c == null) return;

        c.setNome(txtNome.getText());
        c.setCpf(txtCpf.getText());
        c.setTelefone(txtTel.getText());

        service.atualizar(c);
        atualizarTabela();

        JOptionPane.showMessageDialog(this, "Atualizado!");
    }

    // Remove cliente selecionado
    private void removerSelecionado() {
        int r = tabela.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Selecione");
            return;
        }

        int id = (int) modelo.getValueAt(r, 0);

        service.remover(id);
        atualizarTabela();

        JOptionPane.showMessageDialog(this, "Removido!");
    }

    // Limpa os campos
    private void limpar() {
        txtNome.setText("");
        txtCpf.setText("");
        txtTel.setText("");
    }

    // Recarrega a tabela com os dados do arquivo
    private void atualizarTabela() {
        modelo.setRowCount(0);

        List<Cliente> lista = service.listar();

        for (Cliente c : lista) {
            modelo.addRow(new Object[]{
                    c.getId(), c.getNome(), c.getCpf(), c.getTelefone()
            });
        }
    }
}
