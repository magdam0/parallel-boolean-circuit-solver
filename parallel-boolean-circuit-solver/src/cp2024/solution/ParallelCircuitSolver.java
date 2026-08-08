package cp2024.solution;

import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Semaphore;

import cp2024.circuit.*;

public class ParallelCircuitSolver implements CircuitSolver {

    private ExecutorService pool = Executors.newCachedThreadPool();

    private boolean acceptComputations = true;
    private Semaphore mutex = new Semaphore(1, true);

    public ParallelCircuitSolver() { }

    @Override
    public CircuitValue solve(Circuit c) {
        CircuitValue cv;
        try {
            mutex.acquire();
            if (acceptComputations) {
                CircuitNode root = c.getRoot();
                NodeType exprType = root.getType();
                Runnable task;
                AtomicHandle handle = new AtomicHandle();
                if (exprType == NodeType.LEAF) {
                    task = new ParalellLeafSolver(root, pool, handle);
                }
                else if (exprType == NodeType.IF) {
                    task = new ParalellIfSolver(root, pool, handle);
                }
                else {
                    task = new ParalellOtherExprSolver(root, pool, handle);
                }
                pool.submit(task);
                cv = new ParallelCircuitValue(handle);
            }
            else {
                cv = new ParallelCircuitValue();
            } 
        } catch (InterruptedException e) {
            cv = new ParallelCircuitValue();
        }
        mutex.release();
        return cv;
    }

    @Override
    public void stop() {
        try {
            mutex.acquire();
            acceptComputations = false;
            pool.shutdownNow();
        } catch (InterruptedException e) {
            // cannot print to System.out
        }
        mutex.release();
    }
}
