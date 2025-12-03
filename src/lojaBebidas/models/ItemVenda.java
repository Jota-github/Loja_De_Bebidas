package lojaBebidas.models;

import java.io.Serializable;

public class ItemVenda implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id; // diferente do ID da bebida
    private Bebida bebida;
    private int quantidade;

    // constructor
    public ItemVenda(int id, Bebida bebida, int quantidade) {
        this.id = id;
        this.bebida = bebida;
        this.quantidade = quantidade;
    }

    public double getSubtotal() {
        return bebida.getPreco() * quantidade;
    }

    // getters e setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    
    public Bebida getBebida() {
        return bebida;
    }

    public void setBebida(Bebida bebida) {
        this.bebida = bebida;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }
}
