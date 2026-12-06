package Locks;


public class LockBakery extends Locks {
    private ValorVolatil[] turnos;
    private int N;

    public LockBakery(int n) {
        this.N = n; 
        this.turnos = new ValorVolatil[N];
        
        for (int i = 0; i < N; i++) {
            this.turnos[i] = new ValorVolatil(0);
        }
    }

    private boolean comparar(int idA, int idB) {
        int turnoA = turnos[idA].getValor();
        int turnoB = turnos[idB].getValor();

        return turnoA > turnoB || (turnoA == turnoB && idA > idB);
    }

    @Override
    public void takeLock(int id) {
        turnos[id].setValor(1); 
        int max = -1;
        for (int i = 0; i < N; i++) {
            if (max < turnos[i].getValor()) {
                max = turnos[i].getValor();
            }
        }
        turnos[id].setValor(max + 1);
        
        // Bucle de espera activa
        for (int j = 0; j < N; j++) {
            if (j != id) {
                while (turnos[j].getValor() != 0 && comparar(id, j)) {
                    //Espera activa
                }
            }
        }
    }

    @Override
    public void releaseLock(int id) {
        this.turnos[id].setValor(0);
    }
}
