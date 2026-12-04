package model;

/**
 * OOP PILLAR 1 - ABSTRACT CLASS.
 *
 * Shape is the base blueprint for every geometric figure in the calculator.
 * It cannot be instantiated. It declares the abstract methods that every
 * concrete subclass MUST implement (area, perimeter, getDimensionLabels)
 * and provides shared, reusable behaviour (name handling, formatting,
 * toString) so subclasses do not repeat it.
 */
public abstract class Shape implements Describable {

    private final String name;

    protected Shape(String name) {
        this.name = name;
    }

    /** @return the surface area of the shape. Implemented by each subclass. */
    public abstract double area();

    /** @return the perimeter (circumference for circles). Implemented by each subclass. */
    public abstract double perimeter();

    /** @return the formula used for the area, shown in the GUI. */
    public abstract String areaFormula();

    /** @return the formula used for the perimeter, shown in the GUI. */
    public abstract String perimeterFormula();

    /** @return the name of the shape, e.g. "Circle". */
    public String getName() {
        return name;
    }

    /** Shared (concrete) behaviour inherited by all shapes. */
    public String formatValue(double value) {
        return String.format("%.2f", value);
    }

    /** Default implementation of the Describable interface; may be overridden. */
    @Override
    public String describe() {
        return name + " | Area = " + formatValue(area())
                + " | Perimeter = " + formatValue(perimeter());
    }

    @Override
    public String toString() {
        return name;
    }
}
