package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import lojaBebidas.models.*;
import service.BebidaService;
import dao.BebidaDAO;
import java.awt.*;
import java.util.List;

public class PainelBebidas extends JFrame {

    private BebidaService service = new BebidaService();
    private BebidaDAO dao = new BebidaDAO();

    // Tabela que mostra as bebidas
    private JTable tabela;
    private DefaultTableModel modelo;

    // Campos do formulário (lado direito)
    private JTextField txtId, txtNome, txtMarca, txtPreco, txtEstoque, txtEstoqueMinimo;
    private JButton btnSalvar;

    // Controle de edição
    private boolean editando = false; // True quando está editando um item
    private int idEditando = -1;      // Guarda o ID da bebida editada

    public PainelBebidas() {

        setTitle("Gerenciar Bebidas");
        setSize(800, 450);
        setLocationRelativeTo(null);

        // Modelo da tabela (impede edição das células)
        modelo = new DefaultTableModel(
            new Object[]{"ID", "Nome", "Marca", "Preço", "Estoque", "Mínimo"}, 0
        ) {
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tabela = new JTable(modelo);
        atualizarTabela(); // Preenche a tabela com os dados salvos

        // Formulário para cadastrar/editar bebidas
        JPanel form = new JPanel(new GridLayout(6, 2, 6, 6));

        txtId = new JTextField();  
        txtId.setEditable(false); // ID não pode ser alterado manualmente

        txtNome = new JTextField();
        txtMarca = new JTextField();
        txtPreco = new JTextField();
        txtEstoque = new JTextField();
        txtEstoqueMinimo = new JTextField();

        // Adiciona componentes ao formulário
        form.add(new JLabel("ID:")); form.add(txtId);
        form.add(new JLabel("Nome:")); form.add(txtNome);
        form.add(new JLabel("Marca:")); form.add(txtMarca);
        form.add(new JLabel("Preço:")); form.add(txtPreco);
        form.add(new JLabel("Estoque:")); form.add(txtEstoque);
        form.add(new JLabel("Estoque mínimo:")); form.add(txtEstoqueMinimo);

        // Botões inferiores
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));

        btnSalvar = new JButton("Salvar (Novo)");
        JButton btnEditar = new JButton("Editar selecionado");
        JButton btnRemover = new JButton("Remover selecionado");
        JButton btnLimpar = new JButton("Limpar");

        botoes.add(btnSalvar);
        botoes.add(btnEditar);
        botoes.add(btnRemover);
        botoes.add(btnLimpar);

        // ============================
        // AÇÃO DO BOTÃO SALVAR
        // ============================
        btnSalvar.addActionListener(e -> {
            try {
                // Lê os valores do formulário
                String nome = txtNome.getText().trim();
                String marca = txtMarca.getText().trim();
                double preco = Double.parseDouble(txtPreco.getText().trim());
                int estoque = Integer.parseInt(txtEstoque.getText().trim());
                int minimo = Integer.parseInt(txtEstoqueMinimo.getText().trim());

                if (!editando) {
                    // *** CADASTRAR NOVA BEBIDA ***
                    bebidasNaturais b = new bebidasNaturais();
                    b.setId(dao.gerarNovoId());
                    b.setNome(nome);
                    b.setMarca(marca);
                    b.setPreco(preco);
                    b.setEstoque(estoque);
                    b.setEstoqueMinimo(minimo);

                    service.cadastrar(b);

                    JOptionPane.showMessageDialog(this, "Bebida cadastrada.");
                } 
                else {
                    // *** EDITAR BEBIDA EXISTENTE ***
                    Bebida b = service.buscarPorId(idEditando);

                    if (b == null) {
                        JOptionPane.showMessageDialog(this, "Erro: bebida não encontrada para editar.");
                    } else {
                        b.setNome(nome);
                        b.setMarca(marca);
                        b.setPreco(preco);
                        b.setEstoque(estoque);
                        b.setEstoqueMinimo(minimo);

                        service.atualizar(b);

                        JOptionPane.showMessageDialog(this, "Bebida atualizada.");
                    }

                    editando = false;
                    idEditando = -1;
                    btnSalvar.setText("Salvar (Novo)");
                }

                limparFormulario();
                atualizarTabela();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Verifique os campos numéricos.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        // ============================
        // AÇÃO DO BOTÃO EDITAR
        // ============================
        btnEditar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();

            if (linha < 0) {
                JOptionPane.showMessageDialog(this, "Selecione uma bebida na tabela para editar.");
                return;
            }

            int id = (int) modelo.getValueAt(linha, 0);
            Bebida b = service.buscarPorId(id);

            if (b != null) {
                idEditando = b.getId();
                editando = true;

                // Preenche os campos com os valores atuais
                txtId.setText(String.valueOf(b.getId()));
                txtNome.setText(b.getNome());
                txtMarca.setText(b.getMarca());
                txtPreco.setText(String.valueOf(b.getPreco()));
                txtEstoque.setText(String.valueOf(b.getEstoque()));
                txtEstoqueMinimo.setText(String.valueOf(b.getEstoqueMinimo()));

                btnSalvar.setText("Salvar (Editar)");
            }
        });

        // ============================
        // REMOVER BEBIDA
        // ============================
        btnRemover.addActionListener(e -> {
            int linha = tabela.getSelectedRow();

            if (linha < 0) {
                JOptionPane.showMessageDialog(this, "Selecione uma bebida para remover.");
                return;
            }

            int id = (int) modelo.getValueAt(linha, 0);

            int ok = JOptionPane.showConfirmDialog(
                this,
                "Remover bebida ID " + id + "?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION
            );

            if (ok == JOptionPane.YES_OPTION) {
                if (service.remover(id)) {
                    JOptionPane.showMessageDialog(this, "Removido.");
                    atualizarTabela();
                } else {
                    JOptionPane.showMessageDialog(this, "Erro ao remover.");
                }
            }
        });

        // ============================
        // LIMPAR FORMULÁRIO
        // ============================
        btnLimpar.addActionListener(e -> {
            limparFormulario();
            editando = false;
            idEditando = -1;
            btnSalvar.setText("Salvar (Novo)");
        });

        // Montagem final do painel
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(form, BorderLayout.EAST);
        add(botoes, BorderLayout.SOUTH);

        setVisible(true);
    }

    // Limpa os campos de texto
    private void limparFormulario() {
        txtId.setText("");
        txtNome.setText("");
        txtMarca.setText("");
        txtPreco.setText("");
        txtEstoque.setText("");
        txtEstoqueMinimo.setText("");
    }

    // Atualiza a tabela lendo os dados do arquivo
    private void atualizarTabela() {
        modelo.setRowCount(0); // limpa tabela

        List<Bebida> bebidas = service.listar();

        for (Bebida b : bebidas) {
            modelo.addRow(new Object[]{
                b.getId(),
                b.getNome(),
                b.getMarca(),
                b.getPreco(),
                b.getEstoque(),
                b.getEstoqueMinimo()
            });
        }
    }
}
