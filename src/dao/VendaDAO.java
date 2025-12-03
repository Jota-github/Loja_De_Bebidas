package dao;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import lojaBebidas.models.Venda;

public class VendaDAO {

    private static final String ARQUIVO = "vendas.dat";

    @SuppressWarnings("unchecked")
    public List<Venda> carregar() {

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(ARQUIVO))) {

            // Lê a lista completa de vendas do arquivo
            return (List<Venda>) in.readObject();

        } catch (Exception e) {

            // Se o arquivo ainda não existe, cria uma lista vazia
            return new ArrayList<>();
        }
    }

    public void salvar(List<Venda> lista) {

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(ARQUIVO))) {

            // Escreve a lista de vendas inteira no arquivo
            out.writeObject(lista);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public int gerarNovoId() {
        List<Venda> lista = carregar();
        int maior = 0;

        // Varre as vendas gravadas para achar o maior ID
        for (Venda v : lista) {
            if (v.getId() > maior) {
                maior = v.getId();
            }
        }

        return maior + 1;
    }
}
