package model;

/** Concrete shape: Circle (one dimension - radius). */
public class Circle extends Shape {

    private final double radius;

    public Circle(double radius) {
        super("Circle");
        if (radius <= 0) throw new IllegalArgumentException("Radius must be greater than 0.");
        this.radius = radius;
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }

    @Override
    public double perimeter() {
        return 2 * Math.PI * radius;
    }

    @Override
    public String areaFormula() {
        return "Area = π × r²";
    }

    @Override
    public String perimeterFormula() {
        return "Circumference = 2 × π × r";
    }
}
