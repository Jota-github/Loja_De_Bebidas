package lojaBebidas.models;

import java.io.Serializable;
import java.time.LocalDate;

public class Fatura implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private int id;
    private Venda venda;
    private double total;
    private LocalDate data;

    public Fatura(int id, Venda venda) {
        this.id = id;
        this.venda = venda;
        this.total = venda.getTotal();
        this.data = LocalDate.now();
    }

    public int getId() { return id; }
    public Venda getVenda() { return venda; }
    public double getTotal() { return total; }
    public LocalDate getData() { return data; }
}
