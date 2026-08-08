package cp2024.solution;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import cp2024.circuit.CircuitNode;
import cp2024.circuit.NodeType;

public class ParalellOtherExprSolver extends ParalellExprSolver {

    private AtomicHandle childrenHandle = new AtomicHandle();

    public ParalellOtherExprSolver(CircuitNode root, ExecutorService pool,
                                AtomicHandle pHandle) {
        super(root, pool, pHandle);
    }

    private boolean and() {
        return (childrenHandle.getNrFalse() == 0); 
    }

    private boolean or() {
        return (childrenHandle.getNrTrue() > 0);
    }
    
    private boolean lt() {
        return (childrenHandle.getNrTrue() < threshold);
    }

    private boolean gt() {
        return (childrenHandle.getNrTrue() > threshold);
    }

    @Override
    protected void generateSubtasks() throws InterruptedException {
        for (CircuitNode c : children) {
            if (Thread.interrupted() || childrenInterrupted()) {
                throw new InterruptedException();
            }
            else {
                NodeType cType = c.getType();
                ParalellNodeSolver task;
                if (cType == NodeType.LEAF) {
                    task = new ParalellLeafSolver(c, pool, childrenHandle);
                }
                else if (cType == NodeType.IF) {
                    task = new ParalellIfSolver(c, pool, childrenHandle);
                }
                else {
                    task = new ParalellOtherExprSolver(c, pool, childrenHandle);
                }
                Future f = pool.submit(task);
                subtasks.add(f);
            }
        }
    }

    @Override
    protected boolean checkIfContinue() {
        if (rootType == NodeType.AND) {
            return and();
        }

        else if (rootType == NodeType.OR) {
            return !or();
        }

        else if (rootType == NodeType.LT) {
            return lt();
        }

        else if (rootType == NodeType.GT) {
            return !gt();
        }
        
        return true;
    }

    @Override
    protected boolean childrenInterrupted() {
        return (childrenHandle.getNrInterrupted() > 0);
    }


    @Override
    protected boolean allChildrenDone() {
        return (childrenHandle.getNrTrue()+childrenHandle.getNrFalse() == nrOfChildren);
    }

    @Override
    protected void evalExpr() {
        if (rootType == NodeType.AND) {
            value = and();
        }

        else if (rootType == NodeType.OR) {
            value = or();
        }

        else if (rootType == NodeType.LT) {
            value = lt();
        }

        else if (rootType == NodeType.GT) {
            value = gt();
        }

        else if (rootType == NodeType.NOT) {
            if (childrenHandle.getNrTrue() == 1) {
                value = false;
            }
            else if (childrenHandle.getNrFalse() == 1) {
                value = true;
            }
        }
    }
}
