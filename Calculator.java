import javax.swing.*;
import java.awt.*;
import java.util.Locale;

/** Dependency-free scientific desktop calculator. Requires Java 17 or newer. */
public class Calculator {
    static boolean degrees = true;
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--test")) { selfTest(); return; }
        SwingUtilities.invokeLater(Calculator::open);
    }
    static void open() {
        JFrame frame = new JFrame("Scientific Calculator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JTabbedPane tabs = new JTabbedPane();
        JPanel scientific = new JPanel(new BorderLayout(8, 8));
        JTextField input = new JTextField("", 28);
        input.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 23));
        JTextArea history = new JTextArea(5, 28); history.setEditable(false);
        JCheckBox angle = new JCheckBox("Degrees (uncheck for radians)", true);
        angle.addActionListener(e -> degrees = angle.isSelected());
        JPanel top = new JPanel(new BorderLayout()); top.add(input); top.add(angle, BorderLayout.SOUTH);
        scientific.add(top, BorderLayout.NORTH);
        JPanel keys = new JPanel(new GridLayout(0, 5, 6, 6));
        Runnable calculate = () -> {
            try { String expression = input.getText(); String answer = format(eval(expression));
                history.append(expression + " = " + answer + "\n"); input.setText(answer);
            } catch (IllegalArgumentException ex) { error(frame, ex.getMessage()); }
        };
        for (String key : new String[]{"sin(","cos(","tan(","sqrt(","^","ln(","log(","abs(","(",")","7","8","9","/","C","4","5","6","*","DEL","1","2","3","-","pi","0",".","%","+","= "}) {
            JButton button = new JButton(key.trim());
            button.addActionListener(e -> {
                if (key.trim().equals("=")) calculate.run();
                else if (key.equals("C")) input.setText("");
                else if (key.equals("DEL")) { String s = input.getText(); if (!s.isEmpty()) input.setText(s.substring(0, s.length()-1)); }
                else input.replaceSelection(key);
                input.requestFocusInWindow();
            }); keys.add(button);
        }
        input.addActionListener(e -> calculate.run());
        scientific.add(keys); scientific.add(new JScrollPane(history), BorderLayout.SOUTH);
        tabs.add("Scientific", scientific);
        tabs.add("Algebra", form(new String[]{"Linear: a*x + b = 0", "Quadratic: a*x^2 + b*x + c = 0"}, new String[]{"a", "b", "c"}, (choice, v) -> solve(v[0],v[1],choice == 0 ? 0 : v[2], choice == 0)));
        tabs.add("Geometry", form(new String[]{"Circle (a=radius)","Rectangle (a=width, b=height)","Triangle (a=base, b=height)","Right triangle (a,b=legs)","Sphere (a=radius)","Cylinder (a=radius, b=height)"}, new String[]{"a", "b"}, Calculator::geometry));
        frame.add(tabs); frame.pack(); frame.setMinimumSize(new Dimension(550, 500)); frame.setLocationRelativeTo(null); frame.setVisible(true);
    }
    interface Calculation { String apply(int choice, double[] values); }
    static JPanel form(String[] choices, String[] labels, Calculation fn) {
        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        JComboBox<String> select = new JComboBox<>(choices); panel.add(select);
        JTextField[] fields = new JTextField[labels.length];
        for (int i=0;i<labels.length;i++) { panel.add(new JLabel(labels[i])); fields[i]=new JTextField("0"); panel.add(fields[i]); }
        JLabel result = new JLabel("Enter values, then calculate."); JButton go = new JButton("Calculate");
        go.addActionListener(e -> { try {
            double[] values = new double[fields.length];
            int choice = select.getSelectedIndex();
            int needed = choices.length == 2 ? (choice == 0 ? 2 : 3) : (choice == 0 || choice == 4 ? 1 : 2);
            for(int i=0;i<needed;i++) values[i]=eval(fields[i].getText());
            result.setText(fn.apply(choice, values));
        } catch (IllegalArgumentException ex) { error(panel,ex.getMessage()); } });
        panel.add(go); panel.add(result); return panel;
    }
    static void error(Component parent, String message) { JOptionPane.showMessageDialog(parent,message,"Check input",JOptionPane.ERROR_MESSAGE); }
    static String solve(double a, double b, double c, boolean linear) {
        if (linear || a == 0) {
            double coefficient = linear ? a : b, constant = linear ? b : c;
            if(coefficient == 0) return constant == 0 ? "Infinitely many solutions" : "No solution";
            return "x = " + format(-constant/coefficient);
        }
        double d=b*b-4*a*c;
        if(!Double.isFinite(d)) throw new IllegalArgumentException("Coefficients are too large.");
        if(d < 0) return "x = " + format(-b/(2*a)) + " ± " + format(Math.sqrt(-d)/Math.abs(2*a)) + "i";
        if(d == 0) return "x = " + format(-b/(2*a));
        double q=-0.5*(b+Math.copySign(Math.sqrt(d), b));
        return "x1 = " + format(q/a) + "; x2 = " + format(c/q);
    }
    static String geometry(int choice, double[] v) {
        double a=v[0], b=v[1];
        if(a<=0 || (choice!=0 && choice!=4 && b<=0)) throw new IllegalArgumentException("Dimensions must be positive.");
        return switch(choice) {
            case 0 -> "Area = "+format(Math.PI*a*a)+"; circumference = "+format(2*Math.PI*a);
            case 1 -> "Area = "+format(a*b)+"; perimeter = "+format(2*(a+b));
            case 2 -> "Area = "+format(a*b/2);
            case 3 -> "Hypotenuse = "+format(Math.hypot(a,b));
            case 4 -> "Volume = "+format(4*Math.PI*a*a*a/3)+"; surface = "+format(4*Math.PI*a*a);
            case 5 -> "Volume = "+format(Math.PI*a*a*b)+"; surface = "+format(2*Math.PI*a*(a+b));
            default -> throw new IllegalArgumentException("Unknown shape");
        };
    }
    static String format(double x) {
        if(!Double.isFinite(x)) throw new IllegalArgumentException("Result is outside the supported numeric range.");
        return String.format(Locale.ROOT,"%.12g",x == 0 ? 0 : x);
    }
    static double eval(String text) { return new Parser(text).parse(); }
    static class Parser {
        final String s; int p;
        Parser(String text) { s=text.replaceAll("\\s+", "").toLowerCase(Locale.ROOT); }
        boolean eat(char c) { if(p<s.length() && s.charAt(p)==c) {p++; return true;} return false; }
        double parse() { double x=expression(); if(p!=s.length()) fail("Unexpected input at position "+(p+1)); format(x); return x; }
        double expression() { double x=term(); while(true) { if(eat('+')) x+=term(); else if(eat('-')) x-=term(); else return x; } }
        double term() { double x=unary(); while(true) { if(eat('*')) x*=unary(); else if(eat('/')) {double d=unary(); if(d==0) fail("Cannot divide by zero."); x/=d;} else return x; } }
        double unary() { if(eat('+')) return unary(); if(eat('-')) return -unary(); return power(); }
        double power() { double x=primary(); while(eat('%')) x/=100; if(eat('^')) x=Math.pow(x,unary()); return x; }
        double primary() {
            if(eat('(')) {double x=expression(); if(!eat(')')) fail("Missing closing parenthesis."); return x;}
            int start=p;
            while(p<s.length() && Character.isLetter(s.charAt(p))) p++;
            if(p>start) {
                String name=s.substring(start,p);
                if(name.equals("pi")) return Math.PI; if(name.equals("e")) return Math.E;
                if(!eat('(')) fail("Use function(value).");
                double x=expression(); if(!eat(')')) fail("Missing closing parenthesis.");
                double angle=degrees ? Math.toRadians(x) : x;
                return switch(name) {
                    case "sin" -> Math.sin(angle); case "cos" -> Math.cos(angle);
                    case "tan" -> {if(Math.abs(Math.cos(angle))<1e-14) fail("Tangent is undefined at this angle."); yield Math.tan(angle);}
                    case "sqrt" -> {if(x<0) fail("Square root requires a nonnegative number."); yield Math.sqrt(x);}
                    case "ln", "log" -> {if(x<=0) fail("Logarithms require a positive number."); yield name.equals("ln")?Math.log(x):Math.log10(x);}
                    case "abs" -> Math.abs(x);
                    default -> throw new IllegalArgumentException("Unknown function: "+name);
                };
            }
            while(p<s.length() && (Character.isDigit(s.charAt(p))||s.charAt(p)=='.')) p++;
            if(p<s.length() && s.charAt(p)=='e') { p++; if(p<s.length() && (s.charAt(p)=='+'||s.charAt(p)=='-')) p++; while(p<s.length() && Character.isDigit(s.charAt(p))) p++; }
            try { return Double.parseDouble(s.substring(start,p)); } catch(NumberFormatException ex) { throw new IllegalArgumentException("Enter a valid number at position "+(start+1)); }
        }
        void fail(String message) {throw new IllegalArgumentException(message);}
    }
    static void selfTest() {
        String[] expressions={"2+3*4","(2+3)*4","2^3^2","-2^2","2^-2","sin(30)","sqrt(81)","log(100)","50%*200","1e-3+1"};
        double[] expected={14,20,512,-4,.25,.5,9,2,100,1.001};
        for(int i=0;i<expressions.length;i++) if(Math.abs(eval(expressions[i])-expected[i])>1e-9) throw new AssertionError(expressions[i]);
        for(String invalid:new String[]{"1/0","sqrt(-1)","log(0)","tan(90)","2+","(1+2","2x3"}) {
            try {eval(invalid); throw new AssertionError("Accepted "+invalid);} catch(IllegalArgumentException expectedError) { }
        }
        if(!solve(1,-3,2,false).contains("x2")) throw new AssertionError("Quadratic");
        if(!solve(1,0,1,false).contains("i")) throw new AssertionError("Complex roots");
        if(!solve(0,0,0,true).contains("Infinitely")) throw new AssertionError("Degenerate linear");
        if(!geometry(3,new double[]{3,4}).contains("5.000")) throw new AssertionError("Pythagoras");
        degrees=false; if(Math.abs(eval("sin(pi/2)")-1)>1e-9) throw new AssertionError("Radians"); degrees=true;
        System.out.println("All 22 calculator checks passed.");
    }
}
