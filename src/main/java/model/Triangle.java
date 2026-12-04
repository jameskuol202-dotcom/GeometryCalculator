package model;

/** Concrete shape: Triangle defined by its three sides (Heron's formula). */
public class Triangle extends Shape {

    private final double a;
    private final double b;
    private final double c;

    public Triangle(double a, double b, double c) {
        super("Triangle");
        if (a <= 0 || b <= 0 || c <= 0)
            throw new IllegalArgumentException("All sides must be greater than 0.");
        if (a + b <= c || a + c <= b || b + c <= a)
            throw new IllegalArgumentException("These sides cannot form a triangle.");
        this.a = a;
        this.b = b;
        this.c = c;
    }

    @Override
    public double area() {
        double s = perimeter() / 2;
        return Math.sqrt(s * (s - a) * (s - b) * (s - c));
    }

    @Override
    public double perimeter() {
        return a + b + c;
    }

    @Override
    public String areaFormula() {
        return "Area = √(s(s−a)(s−b)(s−c)), s = (a+b+c)/2";
    }

    @Override
    public String perimeterFormula() {
        return "Perimeter = a + b + c";
    }
}
