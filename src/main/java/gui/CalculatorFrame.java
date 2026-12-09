package gui;

import model.CalculationRecord;
import model.Describable;
import model.Shape;
import model.ShapeFactory;
import model.HistoryRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.sql.SQLException;

/**
 * Main window of the Geometry Calculator.
 *
 * Layout: shape selector + dynamic input fields (left), results + formulas
 * (right-top), history table (bottom). Buttons: Calculate, Reset, Clear History.
 *
 * POLYMORPHISM in action: calculate() holds a plain "Shape" reference and
 * calls area()/perimeter()/describe() - the JVM executes the version that
 * belongs to the real object (Circle, Triangle, ...).
 */
public class CalculatorFrame extends JFrame {

    private static final Color ACCENT = new Color(37, 99, 235);
    private static final Color BG = new Color(248, 250, 252);
    private static final Color PLACEHOLDER_COLOR = new Color(148, 163, 184);
    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 20);
    private static final Font LABEL_FONT = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font BOLD_FONT = new Font("SansSerif", Font.BOLD, 14);

    private final JComboBox<ShapeFactory.Type> shapeCombo = new JComboBox<>(ShapeFactory.Type.values());
    private final JPanel inputPanel = new JPanel(new GridBagLayout());
    private final List<JTextField> inputFields = new ArrayList<>();

    private final JLabel areaValue = valueLabel();
    private final JLabel perimeterValue = valueLabel();
    private final JLabel areaFormula = formulaLabel();
    private final JLabel perimeterFormula = formulaLabel();
    private final JLabel statusLabel = new JLabel(" ");

    private final DefaultTableModel historyModel =
            new DefaultTableModel(new String[]{"Time", "Shape", "Area", "Perimeter"}, 0) {
                @Override
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            };
    private final List<Describable> history = new ArrayList<>();

    public CalculatorFrame() {
        super("Geometry Calculator - Abstract Class, Interface & Polymorphism");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildHistory(), BorderLayout.SOUTH);

        shapeCombo.addActionListener(e -> rebuildInputs());
        rebuildInputs();
        loadHistoryFromDatabase();

        setMinimumSize(new Dimension(820, 640));
        pack();
        setLocationRelativeTo(null);
    }

    // ---------------------------------------------------------------- UI building

    private JComponent buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel title = new JLabel("Geometry Calculator");
        title.setFont(TITLE_FONT);
        JLabel sub = new JLabel("Choose a shape, enter its dimensions, and calculate area & perimeter.");
        sub.setFont(LABEL_FONT);
        sub.setForeground(Color.GRAY);
        p.add(title, BorderLayout.NORTH);
        p.add(sub, BorderLayout.SOUTH);
        return p;
    }

    private JComponent buildCenter() {
        JPanel center = new JPanel(new GridLayout(1, 2, 12, 12));
        center.setOpaque(false);
        center.add(buildInputCard());
        center.add(buildResultCard());
        return center;
    }

    private JComponent buildInputCard() {
        JPanel card = card("Input");
        card.setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        top.setOpaque(false);
        JLabel l = new JLabel("Shape:  ");
        l.setFont(BOLD_FONT);
        shapeCombo.setFont(LABEL_FONT);
        top.add(l);
        top.add(shapeCombo);

        inputPanel.setOpaque(false);

        JButton calc = new JButton("Calculate");
        styleButton(calc, true);
        calc.addActionListener(e -> calculate());

        JButton reset = new JButton("Reset");
        styleButton(reset, false);
        reset.addActionListener(e -> reset());

        getRootPane().setDefaultButton(calc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(calc);
        buttons.add(reset);

        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.setOpaque(false);
        statusLabel.setFont(LABEL_FONT);
        statusLabel.setPreferredSize(new Dimension(300, 40));
        statusLabel.setVerticalAlignment(SwingConstants.TOP);
        south.add(statusLabel, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);

        card.add(top, BorderLayout.NORTH);
        card.add(inputPanel, BorderLayout.CENTER);
        card.add(south, BorderLayout.SOUTH);
        return card;
    }

    private JComponent buildResultCard() {
        JPanel card = card("Result");
        card.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(4, 0, 4, 0);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        g.gridy = 0;
        card.add(boldLabel("Area"), g);
        g.gridy = 1;
        card.add(areaValue, g);
        g.gridy = 2;
        card.add(areaFormula, g);
        g.gridy = 3;
        g.insets = new Insets(18, 0, 4, 0);
        card.add(boldLabel("Perimeter"), g);
        g.insets = new Insets(4, 0, 4, 0);
        g.gridy = 4;
        card.add(perimeterValue, g);
        g.gridy = 5;
        card.add(perimeterFormula, g);
        g.gridy = 6;
        g.weighty = 1;
        card.add(Box.createVerticalGlue(), g);
        return card;
    }

    private JComponent buildHistory() {
        JPanel card = card("History");
        card.setLayout(new BorderLayout(8, 8));
        JTable table = new JTable(historyModel);
        table.setFont(LABEL_FONT);
        table.setRowHeight(24);
        table.getTableHeader().setFont(BOLD_FONT);

        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(0).setMaxWidth(120);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                        boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                setHorizontalAlignment(SwingConstants.RIGHT);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 10));
                return this;
            }
        };
        table.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

        JScrollPane sp = new JScrollPane(table);
        sp.setPreferredSize(new Dimension(700, 150));

        JButton clear = new JButton("Clear History");
        styleButton(clear, false);
        clear.addActionListener(e -> {
            historyModel.setRowCount(0);
            history.clear();
            try {
                HistoryRepository.clearAll();
            } catch (SQLException sqlEx) {
                setStatus("Cleared UI, but DB clear failed: " + sqlEx.getMessage(), new Color(180, 83, 9));
            }
        });

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        south.setOpaque(false);
        south.add(clear);
        card.add(sp, BorderLayout.CENTER);
        card.add(south, BorderLayout.SOUTH);
        return card;
    }

    private JPanel card(String title) {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(203, 213, 225)), title),
                BorderFactory.createEmptyBorder(8, 10, 10, 10)));
        return p;
    }

    private static JLabel boldLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(BOLD_FONT);
        return l;
    }

    private static JLabel valueLabel() {
        JLabel l = new JLabel("—");
        l.setFont(new Font("SansSerif", Font.BOLD, 28));
        l.setForeground(PLACEHOLDER_COLOR);
        return l;
    }

    private static JLabel formulaLabel() {
        JLabel l = new JLabel(" ");
        l.setFont(new Font("SansSerif", Font.ITALIC, 13));
        l.setForeground(Color.GRAY);
        return l;
    }

    private void styleButton(JButton btn, boolean primary) {
        btn.setFont(BOLD_FONT);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? ACCENT : new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        if (primary) {
            btn.setBackground(ACCENT);
            btn.setForeground(Color.WHITE);
            btn.setOpaque(true);
        } else {
            btn.setBackground(Color.WHITE);
            btn.setForeground(new Color(30, 41, 59));
            btn.setOpaque(true);
        }
    }

    // ---------------------------------------------------------------- behaviour

    /** Rebuilds the input fields to match the selected shape. */
    private void rebuildInputs() {
        inputPanel.removeAll();
        inputFields.clear();
        ShapeFactory.Type type = (ShapeFactory.Type) shapeCombo.getSelectedItem();
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 0, 5, 8);
        g.anchor = GridBagConstraints.WEST;
        int row = 0;
        for (String name : type.getFields()) {
            g.gridx = 0;
            g.gridy = row;
            g.weightx = 0;
            g.fill = GridBagConstraints.NONE;
            JLabel l = new JLabel(name + ":");
            l.setFont(LABEL_FONT);
            inputPanel.add(l, g);

            JTextField tf = new JTextField(10);
            tf.setFont(LABEL_FONT);
            g.gridx = 1;
            g.weightx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            inputPanel.add(tf, g);
            inputFields.add(tf);
            row++;
        }
        // push content to the top
        g.gridx = 0;
        g.gridy = row;
        g.weighty = 1;
        inputPanel.add(Box.createVerticalGlue(), g);

        clearResult();
        setStatus(" ", Color.BLACK);
        inputPanel.revalidate();
        inputPanel.repaint();
        if (!inputFields.isEmpty()) inputFields.get(0).requestFocusInWindow();
    }

    private void calculate() {
        ShapeFactory.Type type = (ShapeFactory.Type) shapeCombo.getSelectedItem();
        try {
            double[] values = new double[inputFields.size()];
            for (int i = 0; i < values.length; i++) {
                String text = inputFields.get(i).getText().trim().replace(',', '.');
                if (text.isEmpty())
                    throw new IllegalArgumentException(type.getFields()[i] + " is empty.");
                try {
                    values[i] = Double.parseDouble(text);
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException(type.getFields()[i] + " must be a number.");
                }
            }

            // POLYMORPHISM: a single Shape reference, different behaviour per real class
            Shape shape = ShapeFactory.create(type, values);

            areaValue.setText(shape.formatValue(shape.area()));
            perimeterValue.setText(shape.formatValue(shape.perimeter()));
            areaValue.setForeground(ACCENT);
            perimeterValue.setForeground(ACCENT);
            areaFormula.setText(shape.areaFormula());
            perimeterFormula.setText(shape.perimeterFormula());

            CalculationRecord record = new CalculationRecord(shape);
            history.add(record); // stored through the Describable interface
            historyModel.insertRow(0, new Object[]{
                    record.getTime(), shape.getName(),
                    shape.formatValue(shape.area()), shape.formatValue(shape.perimeter())});

            try {
                HistoryRepository.save(record);
                setStatus("Calculated " + shape.getName() + " at " + record.getTime(), new Color(22, 128, 61));
            } catch (SQLException sqlEx) {
                setStatus("Calculated, but DB save failed: " + sqlEx.getMessage(), new Color(180, 83, 9));
            }
        } catch (IllegalArgumentException ex) {
            clearResult();
            setStatus("Error: " + ex.getMessage(), new Color(185, 28, 28));
        }
    }

    private void reset() {
        for (JTextField tf : inputFields) tf.setText("");
        clearResult();
        setStatus(" ", Color.BLACK);
        if (!inputFields.isEmpty()) inputFields.get(0).requestFocusInWindow();
    }

    private void clearResult() {
        areaValue.setText("—");
        perimeterValue.setText("—");
        areaValue.setForeground(PLACEHOLDER_COLOR);
        perimeterValue.setForeground(PLACEHOLDER_COLOR);
        areaFormula.setText(" ");
        perimeterFormula.setText(" ");
    }

    private void loadHistoryFromDatabase() {
        try {
            historyModel.setRowCount(0);
            for (String[] row : HistoryRepository.findAll()) {
                historyModel.addRow(row);
            }
        } catch (SQLException sqlEx) {
            setStatus("DB not connected: " + sqlEx.getMessage(), new Color(180, 83, 9));
        }
    }

    private void setStatus(String msg, Color c) {
        statusLabel.setText("<html>" + msg.replace("&", "&amp;").replace("<", "&lt;") + "</html>");
        statusLabel.setForeground(c);
    }

    /** Test helper: fills fields and presses Calculate (used for screenshots/tests). */
    void fillAndCalculate(String... vals) {
        for (int i = 0; i < vals.length && i < inputFields.size(); i++) inputFields.get(i).setText(vals[i]);
        calculate();
    }

    void selectShape(ShapeFactory.Type t) {
        shapeCombo.setSelectedItem(t);
    }
}