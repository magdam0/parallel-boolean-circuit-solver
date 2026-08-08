package cp2024.solution;

import cp2024.circuit.*;

import java.util.concurrent.ExecutorService;

public abstract class ParalellNodeSolver implements Runnable {
    protected AtomicHandle parentHandle;
    protected ExecutorService pool;
    protected CircuitNode root;

    protected boolean value;

    public ParalellNodeSolver(CircuitNode root, ExecutorService pool, AtomicHandle pHandle) {
        this.root = root;
        this.pool = pool;
        this.parentHandle = pHandle;     
    }
}
