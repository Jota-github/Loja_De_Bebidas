package lojaBebidas.models;
import java.io.Serializable;
import java.time.LocalDate;

public abstract class Bebida implements Serializable{
	private static final long serialVersionUID = 1L;
	
    private int id;
    private String nome;
    private String marca;
    private double preco;
    private LocalDate dataValidade;
    private int estoque;
    private int estoqueMinimo;
    private int volumeMl;

    // constructors
    public Bebida() {}

    public Bebida(int id, String nome, String marca, double preco, int diaValidade, int mesValidade, int anoValidade, int estoque, int estoqueMinimo, int volumeMl) {
        this.id = id;
        this.nome = nome;
        this.marca = marca;
        this.preco = preco;
        this.dataValidade = LocalDate.of(anoValidade, mesValidade, diaValidade);
        this.estoque = estoque;
        this.estoqueMinimo = estoqueMinimo;
        this.volumeMl = volumeMl;
    }
    
    @Override
    public String toString() {
        return nome + " (ID: " + id + ")";
    }
    
    // getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    
    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }
    
    public LocalDate getValidade() { return dataValidade; }
    public void setValidade (int dia, int mes, int ano) { dataValidade = LocalDate.of(ano, mes, dia); }
    
    public int getEstoque() { return estoque; }
    public void setEstoque(int estoque) { this.estoque = estoque; }
    
    public int getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(int estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }
    
    public int getVolumeMl() { return volumeMl; }
    public void setVolumeMl(int volumeMl) { this.volumeMl = volumeMl; }
    
    public boolean precisaReporEstoque () {
    	return estoque <= estoqueMinimo;
    }
    
    public void repor (int novos) {
    	this.estoque += novos;
    	System.out.println("Estoque de " + this.nome +" reposto, estoque atual = " + this.estoque + " itens");
    }
    
}
