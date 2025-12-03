package lojaBebidas.models;

public class bebidasAlcoolicas extends Bebida{
	private static final long serialVersionUID = 1L;
	
	private int teorAlcoolico;
	
	public int getTeorAlcolico() { return this.teorAlcoolico; }
	public void setTeorAlcoolico (int teor) { this.teorAlcoolico = teor; }
}
