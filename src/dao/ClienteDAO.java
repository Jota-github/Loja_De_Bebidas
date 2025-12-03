package dao;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import lojaBebidas.models.Cliente;

public class ClienteDAO {

    // Arquivo onde os clientes serão gravados
    private static final String FILE = "clientes.dat";

    @SuppressWarnings("unchecked")
    public List<Cliente> carregar() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE))) {

            // Lê a lista completa de clientes do arquivo
            return (List<Cliente>) ois.readObject();

        } catch (Exception e) {

            // Caso não exista, inicia uma lista vazia
            return new ArrayList<>();
        }
    }

    public void salvar(List<Cliente> lista) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE))) {

            // Grava toda a lista de clientes no arquivo
            oos.writeObject(lista);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public int gerarNovoId() {
        int maior = 0;

        // Pega o maior ID existente no arquivo
        for (Cliente c : carregar()) {
            if (c.getId() > maior) {
                maior = c.getId();
            }
        }

        // Novo ID será o próximo
        return maior + 1;
    }
}
