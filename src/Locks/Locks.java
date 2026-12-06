package Locks;

public abstract class Locks {
    public abstract void takeLock(int id);
    public abstract void releaseLock(int id);
}