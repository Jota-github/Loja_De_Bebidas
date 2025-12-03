package dao;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import lojaBebidas.models.Fatura;

public class FaturaDAO {

    private static final String FILE = "faturas.dat";

    @SuppressWarnings("unchecked")
    public List<Fatura> carregar() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE))) {

            // Lê a lista de faturas salva anteriormente
            return (List<Fatura>) ois.readObject();

        } catch (Exception e) {

            // Se arquivo não existir, retorna lista vazia
            return new ArrayList<>();
        }
    }

    public void salvar(List<Fatura> lista) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE))) {

            // Salva a lista completa de faturas
            oos.writeObject(lista);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int gerarNovoId() {

        int maior = 0;

        // Procura o maior ID dentro do arquivo
        for (Fatura f : carregar()) {
            if (f.getId() > maior) {
                maior = f.getId();
            }
        }

        return maior + 1;
    }
}
