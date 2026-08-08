package cp2024.solution;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import cp2024.circuit.CircuitNode;
import cp2024.circuit.NodeType;
import cp2024.circuit.ThresholdNode;

public abstract class ParalellExprSolver extends ParalellNodeSolver {

    protected NodeType rootType;
    protected int threshold;    
    
    protected CircuitNode[] children;
    protected int nrOfChildren;
    protected ArrayList<Future> subtasks = new ArrayList<Future>();

    public ParalellExprSolver(CircuitNode root, ExecutorService pool,
                                AtomicHandle pHandle) {
        super(root, pool, pHandle);
        rootType = root.getType();
    }

    protected void cancelSubtasks() {
        for (Future f : subtasks) {
            f.cancel(true);
        }
    }

    protected abstract void generateSubtasks() throws InterruptedException;
    protected abstract boolean checkIfContinue();
    protected abstract boolean childrenInterrupted();
    protected abstract boolean allChildrenDone();    
    protected abstract void evalExpr();

    @Override
    public void run() {
        try {
            // Extracting expr args & generating subtasks
            children = root.getArgs();
            nrOfChildren = children.length;
            if (rootType == NodeType.LT || rootType == NodeType.GT) {
                threshold = ((ThresholdNode) root).getThreshold(); 
            }
            generateSubtasks();

            boolean notDone = true;

            // Expr is being calculated
            while (!allChildrenDone()) {
                if (Thread.interrupted() || childrenInterrupted()) {
                    throw new InterruptedException();
                }
                else {
                    notDone = checkIfContinue();
                    if (!notDone) { // Expr can already be evaluated
                        cancelSubtasks();
                        break;
                    }
                } 
            }

            if (Thread.interrupted()) {
                throw new InterruptedException();
            }
            else {
                // Evaluating the calculated expression
                // & reporting to the parent
                evalExpr();
                parentHandle.reportValue(value);
            }

        } catch (InterruptedException e) {
            parentHandle.reportInterruption();
            cancelSubtasks();
        } 
    }
}
