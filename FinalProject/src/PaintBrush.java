import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class PaintBrush extends JFrame {

    private Color currentColor = Color.BLACK;
    private String selectedShape = "Line"; // Line, Rect, Oval, Free, Eraser
    private boolean isFilled = false;
    private boolean isDotted = false;

    // عملنا array يخزن اي شكل بنرسمه
    private ArrayList<ShapeEntity> shapesList = new ArrayList<>();

    public PaintBrush() {
        setTitle("Abstract Paint Brush");
        setSize(1100, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        //  لوحة التحكم
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        controlPanel.setBackground(new Color(240, 240, 240));

        // زراير الألوان
        JButton btnRed = createColorBtn(Color.RED);
        JButton btnGreen = createColorBtn(Color.GREEN);
        JButton btnBlue = createColorBtn(Color.BLUE);
        JButton btnBlack = createColorBtn(Color.BLACK);

        // زراير الأشكال والعمليات
        JButton btnLine = new JButton("Line");
        JButton btnRect = new JButton("Rectangle");
        JButton btnOval = new JButton("Oval");
        JButton btnFree = new JButton("Free Hand");
        JButton btnEraser = new JButton("Eraser");
        JButton btnUndo = new JButton("Undo");
        JButton btnClear = new JButton("Clear All");


        JCheckBox chkFilled = new JCheckBox("Filled");
        JCheckBox chkDotted = new JCheckBox("Dotted");

        // ضفنا هنا الاكشن للزراير
        btnLine.addActionListener(e -> selectedShape = "Line");
        btnRect.addActionListener(e -> selectedShape = "Rect");
        btnOval.addActionListener(e -> selectedShape = "Oval");
        btnFree.addActionListener(e -> selectedShape = "Free");
        btnEraser.addActionListener(e -> selectedShape = "Eraser");
        chkFilled.addActionListener(e -> isFilled = chkFilled.isSelected());
        chkDotted.addActionListener(e -> isDotted = chkDotted.isSelected());

        btnUndo.addActionListener(e -> {
            if (!shapesList.isEmpty()) {
                shapesList.remove(shapesList.size() - 1);
                repaint();
            }
        });

        btnClear.addActionListener(e -> {
            shapesList.clear();
            repaint();
        });

        // ضفنا العناصر للوحة التحكم
        controlPanel.add(new JLabel("Colors: "));
        controlPanel.add(btnRed); controlPanel.add(btnGreen); controlPanel.add(btnBlue); controlPanel.add(btnBlack);
        controlPanel.add(new JSeparator(JSeparator.VERTICAL));
        controlPanel.add(new JLabel("Shapes: "));
        controlPanel.add(btnLine); controlPanel.add(btnRect); controlPanel.add(btnOval); controlPanel.add(btnFree);
        controlPanel.add(new JSeparator(JSeparator.VERTICAL));
        controlPanel.add(btnEraser);
        controlPanel.add(chkFilled); controlPanel.add(chkDotted);
        controlPanel.add(btnUndo); controlPanel.add(btnClear);

        // المكان اللي هنرسم فيه ( لوحة الرسم )
        DrawingPanel paintPanel = new DrawingPanel();
        paintPanel.setBackground(Color.WHITE);

        add(controlPanel, BorderLayout.NORTH);
        add(paintPanel, BorderLayout.CENTER);
    }


    private JButton createColorBtn(Color c) {
        JButton b = new JButton();
        b.setBackground(c);
        b.setPreferredSize(new Dimension(25, 25));
        b.addActionListener(e -> {
            currentColor = c;
            if (selectedShape.equals("Eraser")) selectedShape = "Free";
        });
        return b;
    }

    class DrawingPanel extends JPanel {
        private int x1, y1, x2, y2;

        public DrawingPanel() {
            MouseAdapter mouseHandler = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    x1 = x2 = e.getX();
                    y1 = y2 = e.getY();

                    if (selectedShape.equals("Free") || selectedShape.equals("Eraser")) {
                        Color c = selectedShape.equals("Eraser") ? Color.WHITE : currentColor;
                        shapesList.add(new ShapeEntity(x1, y1, x2, y2, c, "Line", false, false));
                    }
                    repaint();
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    x2 = e.getX();
                    y2 = e.getY();

                    if (selectedShape.equals("Free") || selectedShape.equals("Eraser")) {
                        Color c = selectedShape.equals("Eraser") ? Color.WHITE : currentColor;
                        shapesList.add(new ShapeEntity(x1, y1, x2, y2, c, "Line", false, false));
                        x1 = x2;
                        y1 = y2;
                    }
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (!selectedShape.equals("Free") && !selectedShape.equals("Eraser")) {
                        shapesList.add(new ShapeEntity(x1, y1, x2, y2, currentColor, selectedShape, isFilled, isDotted));
                    }
                    repaint();
                }
            };
            addMouseListener(mouseHandler);
            addMouseMotionListener(mouseHandler);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // هنا بقوله ارسملي كل الاشكال المتخزنه ف ال array
            for (ShapeEntity s : shapesList) {
                drawSpecificShape(g2d, s);
            }

            if (!selectedShape.equals("Free") && !selectedShape.equals("Eraser")) {
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
                drawSpecificShape(g2d, new ShapeEntity(x1, y1, x2, y2, currentColor, selectedShape, isFilled, isDotted));
            }
        }

        private void drawSpecificShape(Graphics2D g2d, ShapeEntity s) {
            g2d.setColor(s.color);

            // هنا لو عايز اختار الشكل منقط او عادي
            if (s.isDotted) {
                float[] dash = {10.0f};
                g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash, 0.0f));
            } else {
                g2d.setStroke(new BasicStroke(2));
            }

            int startX = Math.min(s.x1, s.x2);
            int startY = Math.min(s.y1, s.y2);
            int width = Math.abs(s.x1 - s.x2);
            int height = Math.abs(s.y1 - s.y2);

            switch (s.type) {
                case "Line":
                    g2d.drawLine(s.x1, s.y1, s.x2, s.y2);
                    break;
                case "Rect":
                    if (s.isFilled) g2d.fillRect(startX, startY, width, height);
                    else g2d.drawRect(startX, startY, width, height);
                    break;
                case "Oval":
                    if (s.isFilled) g2d.fillOval(startX, startY, width, height);
                    else g2d.drawOval(startX, startY, width, height);
                    break;
            }
        }
    }

    // عملنا هنا كلاس علشان نخزن فيه كل بيانات الاشكال المرسومه
    static class ShapeEntity {
        int x1, y1, x2, y2;
        Color color;
        String type;
        boolean isFilled, isDotted;

        ShapeEntity(int x1, int y1, int x2, int y2, Color color, String type, boolean isFilled, boolean isDotted) {
            this.x1 = x1; this.y1 = y1; this.x2 = x2; this.y2 = y2;
            this.color = color; this.type = type; this.isFilled = isFilled; this.isDotted = isDotted;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new PaintBrush().setVisible(true);
        });
    }
}