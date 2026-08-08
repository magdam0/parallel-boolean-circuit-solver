package cp2024.solution;

import java.util.concurrent.ExecutorService;

import cp2024.circuit.CircuitNode;
import cp2024.circuit.LeafNode;

public class ParalellLeafSolver extends ParalellNodeSolver {

    public ParalellLeafSolver(CircuitNode root, ExecutorService pool,
                            AtomicHandle pHandle) {
        super(root, pool, pHandle);
    }

    @Override
    public void run() {
        try {
                value = ((LeafNode) root).getValue();
                parentHandle.reportValue(value);
                
        } catch (InterruptedException e) {
                parentHandle.reportInterruption();
        }
    }
}
