package Locks;


public class LockRompeEmpate extends Locks {
    private ValorVolatil[] in;   // Nivel en la que se encuentra cada hilo
    private ValorVolatil[] last; // Último hilo en entrar a cada nivel
    private int N;

    public LockRompeEmpate(int n) {
        this.N = n; 
        this.in = new ValorVolatil[N];
        this.last = new ValorVolatil[N];
        
        for (int i = 0; i < N; i++) {
            this.in[i] = new ValorVolatil(0);
            this.last[i] = new ValorVolatil(0);
        }
    }

    @Override
    public void takeLock(int id) {
        for (int j = 1; j < N; j++) { 
            this.in[id].setValor(j);    // Indicamos que queremos entrar al nivel j
            this.last[j].setValor(id);  // Somos el último en llegar a este nivel
            
            for (int k = 0; k < N; k++) {
                if (k != id) {
                    while (this.in[k].getValor() >= j && this.last[j].getValor() == id) {
                        //Espera activa
                    }
                }
            }
        }
    }

    @Override
    public void releaseLock(int id) {
        this.in[id].setValor(0);
    }
}

