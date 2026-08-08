package cp2024.solution;

import java.util.concurrent.atomic.AtomicBoolean;

import cp2024.circuit.*;

public class ParallelCircuitValue implements CircuitValue {

    private AtomicHandle rootHandle;
    private AtomicBoolean acceptComputations;

    public ParallelCircuitValue(AtomicHandle rootHandle) {
        this.rootHandle = rootHandle;
        this.acceptComputations = new AtomicBoolean(true);
    }

    public ParallelCircuitValue() {
        this.acceptComputations = new AtomicBoolean(false);
    }
    
    private boolean isCalculated() {
        return (rootHandle.getNrTrue()+rootHandle.getNrFalse() == 1);
    }

    private boolean calcIsInterrupted() {
        return (rootHandle.getNrInterrupted() == 1);
    }

    private boolean getVal() {
        return (rootHandle.getNrTrue() == 1) ? true : false;
    }

    @Override
    public boolean getValue() throws InterruptedException {
        if (!acceptComputations.get()) {
            throw new InterruptedException();
        }
        while (!isCalculated()) {
            if (Thread.interrupted() || calcIsInterrupted()) {
                acceptComputations.set(false);
                throw new InterruptedException();
            }
        }
        return getVal(); 
    }
}
