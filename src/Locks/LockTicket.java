package Locks;

import java.util.concurrent.atomic.AtomicInteger;

public class LockTicket extends Locks{
	private volatile int ticket = 1;	
	private AtomicInteger number;
	
	public LockTicket() {
		this.number = new AtomicInteger(1);
	}
	
	@Override
	public void takeLock(int id) {
		int turn = number.getAndIncrement(); 
		while(turn != ticket) {
			//Espera activa
		}
	}
	
	@Override
	public void releaseLock(int id) {
		++this.ticket; 
	}
}