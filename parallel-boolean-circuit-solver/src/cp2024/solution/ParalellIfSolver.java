package cp2024.solution;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import cp2024.circuit.CircuitNode;
import cp2024.circuit.NodeType;

public class ParalellIfSolver extends ParalellExprSolver {

    private AtomicHandle firstHandle = new AtomicHandle();
    private AtomicHandle secondHandle = new AtomicHandle();
    private AtomicHandle thirdHandle = new AtomicHandle();

    public ParalellIfSolver(CircuitNode root, ExecutorService pool,
                                AtomicHandle pHandle) {
        super(root, pool, pHandle);
    }

    private boolean getValue(AtomicHandle handle) {
        return (handle.getNrTrue() == 1) ? true : false;
    }

    private boolean finished(AtomicHandle handle) {
        return (handle.getNrTrue()+handle.getNrFalse() == 1);
    }
    
    @Override
    protected void generateSubtasks() throws InterruptedException {
        int i = 0;
        AtomicHandle handle;
        for (CircuitNode c : children) {
            if (Thread.interrupted() || childrenInterrupted()) { 
                throw new InterruptedException();
            }
            else {
                i++;
                if (i == 1) {
                    handle = firstHandle;
                }
                else if (i == 2) {
                    handle = secondHandle;
                }
                else {
                    handle = thirdHandle;
                }
                NodeType cType = c.getType();
                ParalellNodeSolver task;
                if (cType == NodeType.LEAF) {
                    task = new ParalellLeafSolver(c, pool, handle);
                }
                else if (cType == NodeType.IF) {
                    task = new ParalellIfSolver(c, pool, handle);
                }
                else {
                    task = new ParalellOtherExprSolver(c, pool, handle);
                }
                
                Future f = pool.submit(task);
                subtasks.add(f);
            }
        }
    }
    
    @Override
    protected boolean checkIfContinue() {
        boolean res = true;
        // A has finished
        if (finished(firstHandle)) {
            boolean valA = getValue(firstHandle);
            if ((valA && finished(secondHandle))
            || (!valA && finished(thirdHandle))) {
                res = false;
            }
        }
        // B and C have finished with the same value
        else if (finished(secondHandle) && finished(thirdHandle) 
            && (getValue(secondHandle) == getValue(thirdHandle))) {
                res = false;
        }
        
        return res;
    }
    
    @Override
    protected boolean childrenInterrupted() {
        return (firstHandle.getNrInterrupted()+secondHandle.getNrInterrupted()+thirdHandle.getNrInterrupted() > 0);
    }
    
    @Override
    protected boolean allChildrenDone() {
        return (firstHandle.getNrTrue()+firstHandle.getNrFalse()
                +secondHandle.getNrTrue()+secondHandle.getNrFalse()
                +thirdHandle.getNrTrue()+thirdHandle.getNrFalse() == nrOfChildren);
    }  
    
    @Override
    protected void evalExpr() {
        // if A has finished
        if (finished(firstHandle)) {
            boolean valA = getValue(firstHandle);
            if (valA && finished(secondHandle)) {
                value = getValue(secondHandle);
            }
            else if (!valA && finished(thirdHandle)) {
                value = getValue(thirdHandle);
            }
        }
        // if B and C have finished with the same value
        else if (finished(secondHandle) && finished(thirdHandle)) {
                boolean valB = getValue(secondHandle);
                boolean valC = getValue(thirdHandle);
                if (valB == valC) {
                    value = valB;
                }
        }
    }
}
