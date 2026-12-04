package model;

/** Concrete shape: Rectangle (width and height). */
public class Rectangle extends Shape {

    private final double width;
    private final double height;

    public Rectangle(double width, double height) {
        super("Rectangle");
        if (width <= 0 || height <= 0)
            throw new IllegalArgumentException("Width and height must be greater than 0.");
        this.width = width;
        this.height = height;
    }

    @Override
    public double area() {
        return width * height;
    }

    @Override
    public double perimeter() {
        return 2 * (width + height);
    }

    @Override
    public String areaFormula() {
        return "Area = width × height";
    }

    @Override
    public String perimeterFormula() {
        return "Perimeter = 2 × (width + height)";
    }
}
