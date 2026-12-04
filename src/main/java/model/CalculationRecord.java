package model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * A history entry. It is NOT a Shape, yet it implements the same
 * Describable interface - demonstrating that an interface is a contract
 * shared by unrelated classes.
 */
public class CalculationRecord implements Describable {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Shape shape;
    private final String time;

    public CalculationRecord(Shape shape) {
        this.shape = shape;
        this.time = LocalTime.now().format(FMT);
    }

    public Shape getShape() {
        return shape;
    }

    public String getTime() {
        return time;
    }

    @Override
    public String describe() {
        return "[" + time + "] " + shape.describe();
    }
}
