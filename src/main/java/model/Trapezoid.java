package model;

/** Concrete shape: Trapezoid (parallel sides a and b, legs c and d, height h). */
public class Trapezoid extends Shape {

    private final double a;
    private final double b;
    private final double legC;
    private final double legD;
    private final double height;

    public Trapezoid(double a, double b, double legC, double legD, double height) {
        super("Trapezoid");
        if (a <= 0 || b <= 0 || legC <= 0 || legD <= 0 || height <= 0)
            throw new IllegalArgumentException("All values must be greater than 0.");
        this.a = a;
        this.b = b;
        this.legC = legC;
        this.legD = legD;
        this.height = height;
    }

    @Override
    public double area() {
        return (a + b) / 2 * height;
    }

    @Override
    public double perimeter() {
        return a + b + legC + legD;
    }

    @Override
    public String areaFormula() {
        return "Area = (a + b) / 2 × height";
    }

    @Override
    public String perimeterFormula() {
        return "Perimeter = a + b + c + d";
    }
}
