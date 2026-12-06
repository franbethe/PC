package Concurrencia;

import java.util.concurrent.Semaphore;

public class LectoresEscritoresSemaforos {
    private final Semaphore e = new Semaphore(1);
    private final Semaphore sLectores = new Semaphore(0);
    private final Semaphore sEscritores = new Semaphore(0);

    private int nLectores;
    private int nEscritores;
    private int lectoresEsperando;
    private int escritoresEsperando;

    public LectoresEscritoresSemaforos(){
        nLectores = 0;
        nEscritores = 0;
        lectoresEsperando = 0;
        escritoresEsperando = 0;
    }

    public void entrarLeer() {
        try {
            e.acquire();
            if (nEscritores > 0 || escritoresEsperando > 0) {
                lectoresEsperando++;
                e.release();
                sLectores.acquire();
            }
            nLectores++;
            
            if (lectoresEsperando > 0) {
                lectoresEsperando--;
                sLectores.release();
            } else {
                e.release();
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void salirLeer() {
        try {
            e.acquire();
            nLectores--;
            
            if (nLectores == 0 && escritoresEsperando > 0) {
                escritoresEsperando--;
                sEscritores.release();
            } else {
                e.release();
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void entrarEscribir() {
        try {
            e.acquire();
            if (nLectores > 0 || nEscritores > 0) {
                escritoresEsperando++;
                e.release();
                sEscritores.acquire();
            }
            nEscritores++;
            e.release();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void salirEscribir() {
        try {
            e.acquire();
            nEscritores--;
            
            if (lectoresEsperando > 0) {
                lectoresEsperando--;
                sLectores.release();
            } else if (escritoresEsperando > 0) {
                escritoresEsperando--;
                sEscritores.release();
            } else {
                e.release();
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

