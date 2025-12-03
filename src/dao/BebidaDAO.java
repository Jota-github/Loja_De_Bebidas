package dao;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import lojaBebidas.models.Bebida;

/**
 * DAO (Data Access Object) responsável por salvar e carregar os dados
 * das bebidas usando arquivos binários (serialização).
 * 
 * É essa classe que garante a persistência da aplicação sem usar banco de dados.
 */
public class BebidaDAO {

    // Nome do arquivo onde os dados das bebidas serão guardados
    private static final String ARQUIVO = "bebidas.dat";

    /**
     * Método para carregar a lista de bebidas gravadas no arquivo.
     * 
     * Ele lê o arquivo "bebidas.dat", desserializa e transforma
     * no List<Bebida> novamente.
     * 
     * @return lista de bebidas lida do arquivo ou lista vazia caso seja a primeira execução
     */
    @SuppressWarnings("unchecked")  // suprime warning de casting da leitura
    public List<Bebida> carregar() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(ARQUIVO))) {

            // Lê o conteúdo e converte para List<Bebida>
            return (List<Bebida>) in.readObject();

        } catch (Exception e) {

            // Se o arquivo ainda não existe, ou deu erro ao ler,
            // retornamos uma lista vazia para o sistema continuar funcionando
            return new ArrayList<>();
        }
    }

    /**
     * Método para salvar a lista de bebidas no arquivo.
     * 
     * Aqui ocorre a serialização: a lista inteira de bebidas
     * é convertida em bytes e gravada no arquivo "bebidas.dat".
     * 
     * @param lista lista de bebidas atualizada
     */
    public void salvar(List<Bebida> lista) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(ARQUIVO))) {

            // Grava a lista inteira no arquivo
            out.writeObject(lista);

        } catch (Exception e) {
            e.printStackTrace(); // exibe erro caso aconteça
        }
    }
    
    /**
     * Gera um novo ID automaticamente.
     * 
     * Ele percorre a lista de bebidas salva e pega o maior ID existente,
     * retornando esse valor + 1.
     * 
     * Isso evita IDs duplicados.
     * 
     * @return novo ID único para uma nova bebida
     */
    public int gerarNovoId() {
        int maior = 0;

        // Percorre todas as bebidas já salvas no arquivo
        for (Bebida b : carregar()) {

            // se achar um ID maior, atualiza
            if (b.getId() > maior) {
                maior = b.getId();
            }
        }

        // o próximo ID é sempre o maior encontrado + 1
        return maior + 1;
    }

}
