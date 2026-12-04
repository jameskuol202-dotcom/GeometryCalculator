package model;

/**
 * OOP PILLAR 2 - INTERFACE.
 *
 * A standard method contract: any class that can describe itself as a
 * human-readable string implements Describable. It is deliberately
 * independent of Shape so that unrelated classes (for example the
 * CalculationRecord history entries) can honour the same contract.
 */
public interface Describable {

    /** @return a one-line, human-readable description of the object. */
    String describe();
}
