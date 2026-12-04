package model;

/**
 * Builds the correct Shape from a shape type and the raw dimension values.
 * Callers (the GUI) only ever see the abstract type Shape - this is what
 * makes POLYMORPHISM possible: one reference type, many behaviours.
 */
public final class ShapeFactory {

    /** Supported shape types and the labels of the inputs each one needs. */
    public enum Type {
        CIRCLE("Circle", "Radius"),
        RECTANGLE("Rectangle", "Width", "Height"),
        TRIANGLE("Triangle", "Side a", "Side b", "Side c"),
        TRAPEZOID("Trapezoid", "Base a", "Base b", "Leg c", "Leg d", "Height");

        private final String label;
        private final String[] fields;

        Type(String label, String... fields) {
            this.label = label;
            this.fields = fields;
        }

        public String[] getFields() {
            return fields;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private ShapeFactory() {
    }

    public static Shape create(Type type, double[] v) {
        switch (type) {
            case CIRCLE:
                return new Circle(v[0]);
            case RECTANGLE:
                return new Rectangle(v[0], v[1]);
            case TRIANGLE:
                return new Triangle(v[0], v[1], v[2]);
            case TRAPEZOID:
                return new Trapezoid(v[0], v[1], v[2], v[3], v[4]);
            default:
                throw new IllegalArgumentException("Unknown shape type");
        }
    }
}
