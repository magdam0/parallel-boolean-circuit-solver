package cp2024.solution;

import java.util.concurrent.atomic.AtomicInteger;

public class AtomicHandle {
    protected AtomicInteger nrFalse;
    protected AtomicInteger nrTrue;
    protected AtomicInteger nrInterrupted;

    public AtomicHandle(AtomicInteger nrFalse, 
                        AtomicInteger nrTrue, 
                        AtomicInteger nrInterrupted) {
        this.nrTrue = nrTrue;
        this.nrFalse = nrFalse;
        this.nrInterrupted = nrInterrupted;
    }

    public AtomicHandle() {
        this.nrTrue = new AtomicInteger(0);
        this.nrFalse = new AtomicInteger(0);
        this.nrInterrupted = new AtomicInteger(0);
    }

    protected void reportValue(boolean val) {
        if (val) {
            nrTrue.incrementAndGet();
        }
        else {
            nrFalse.incrementAndGet();
        }
    }

    protected void reportInterruption() {
        nrInterrupted.incrementAndGet();
    }

    protected int getNrTrue() {
        return nrTrue.get();
    }

    protected int getNrFalse() {
        return nrFalse.get();
    }

    protected int getNrInterrupted() {
        return nrInterrupted.get();
    }
}
