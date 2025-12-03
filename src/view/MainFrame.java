package view;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
    	
        // Título da janela principal
        setTitle("Loja de Bebidas");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // centraliza a janela

        // Painel principal com GridLayout (4 linhas, 1 coluna)
        JPanel painel = new JPanel(new GridLayout(4, 1, 10, 10));

        // Botões principais
        JButton btnBebidas = new JButton("Gerenciar Bebidas");
        JButton btnClientes = new JButton("Gerenciar Clientes");
        JButton btnVendas = new JButton("Registrar Venda");
        JButton btnRelatorios = new JButton("Relatórios");

        // Cada botão abre um painel específico
        btnBebidas.addActionListener(e -> new PainelBebidas());
        btnClientes.addActionListener(e -> new PainelClientes());
        btnVendas.addActionListener(e -> new PainelVendas());
        btnRelatorios.addActionListener(e -> new PainelRelatorios());

        // Adiciona os botões ao painel principal
        painel.add(btnBebidas);
        painel.add(btnClientes);
        painel.add(btnVendas);
        painel.add(btnRelatorios);

        // Adiciona painel na janela
        add(painel);
        setVisible(true);
    }

    public static void main(String[] args) {
    	
        // === Configuração de tema (cores do sistema Swing) ===
        Color MENTA = new Color(200, 245, 230);
        Color MENTA_ESCURO = new Color(160, 220, 200);

        // Define cores padrão para vários componentes do Swing
        UIManager.put("Panel.background", MENTA);
        UIManager.put("Button.background", MENTA_ESCURO);
        UIManager.put("Button.focus", MENTA_ESCURO);
        UIManager.put("Label.background", MENTA);
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.selectionBackground", MENTA_ESCURO);
        UIManager.put("Table.selectionForeground", Color.BLACK);

        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("ComboBox.background", Color.WHITE);

        UIManager.put("OptionPane.background", MENTA);
        UIManager.put("OptionPane.messageForeground", Color.BLACK);
        UIManager.put("OptionPane.foreground", Color.BLACK);
        UIManager.put("OptionPane.border", BorderFactory.createLineBorder(MENTA_ESCURO, 2));

        // Inicia a aplicação
        new MainFrame();
    }
}
