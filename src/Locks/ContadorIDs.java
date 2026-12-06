package Locks;

public class ContadorIDs {
	private int ID;
	private int max;
	
	public ContadorIDs(int max) {
		this.max = max;
		this.ID = 0;
	}

    private synchronized void incrementar() {
    	if(ID + 1 == max)
    		this.ID = 0;
    	else
    		ID++;
    }

    public synchronized int getId() {
    	int id = ID;
    	incrementar();
        return id;
    }
}

