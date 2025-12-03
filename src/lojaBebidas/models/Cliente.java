package lojaBebidas.models;
import java.io.Serializable;

public class Cliente implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String cpf;
    private String nome;
    private String telefone;
    private String email;

    // constructors
    public Cliente() {}

    public Cliente(String cpf, String nome, String telefone, String email) {
        this.cpf = cpf;
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
    }
    
    @Override
    public String toString() {
        return nome + " (ID: " + id + ")";
    }

    // getters e setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

}
