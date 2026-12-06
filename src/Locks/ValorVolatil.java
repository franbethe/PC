package Locks;

public class ValorVolatil {
	private volatile int valor;
	
	public ValorVolatil(int valor) {
		this.valor = valor;
	}

	public int getValor() {
		return valor;
	}

	public void setValor(int valor) {
		this.valor = valor;
	}
}
