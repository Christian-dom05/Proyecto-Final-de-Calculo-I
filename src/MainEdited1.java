import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.Path2D;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.function.DoubleUnaryOperator;

public class MainEdited1 extends JFrame {

    private static final DecimalFormat df = new DecimalFormat("#,##0.00");

    // Campos de entrada
    private JTextField txtX, txtT, txtP, txtK, txtC, txtY, txtL;

    // Áreas de resultados por pestaña
    private JTextArea areaResultados;
    private JTextArea areaOptimizacion;
    private JTextArea areaInterpretacion;

    // Modelos para las tablas visuales
    private DefaultTableModel modeloTablaBeneficio;
    private DefaultTableModel modeloTablaCrecimiento;

    // Pestaña de gráficos
    private PanelGraficos panelGraficos;

    public MainEdited1() {
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("Modelado y Optimización de Servicios Digitales");
        setSize(1050, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
    }

    private void inicializarComponentes() {
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(30, 58, 95));
        panelHeader.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTitulo = new JLabel("PROYECTO SEMESTRAL - CÁLCULO I");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSubtitulo = new JLabel("Modelado, Análisis y Optimización de Servicios Digitales  |  Fecha: " + LocalDate.now());
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitulo.setForeground(new Color(200, 220, 240));

        panelHeader.add(lblTitulo, BorderLayout.NORTH);
        panelHeader.add(lblSubtitulo, BorderLayout.SOUTH);
        add(panelHeader, BorderLayout.NORTH);

        JPanel panelIzquierdo = new JPanel(new BorderLayout(10, 10));
        panelIzquierdo.setPreferredSize(new Dimension(310, 0));
        panelIzquierdo.setBorder(new EmptyBorder(10, 15, 10, 5));

        JPanel panelFormulario = new JPanel(new GridLayout(14, 1, 5, 4));
        panelFormulario.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Parámetros del Sistema",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 13), new Color(30, 58, 95)));

        txtX = crearCampo(panelFormulario, "Número de usuarios (x):", "500");
        txtT = crearCampo(panelFormulario, "Tiempo (t):", "10");
        txtP = crearCampo(panelFormulario, "Precio por usuario (p):", "25");
        txtK = crearCampo(panelFormulario, "Costo variable por usuario (k):", "10");
        txtC = crearCampo(panelFormulario, "Costo fijo (c):", "2000");
        txtY = crearCampo(panelFormulario, "Inversión en infraestructura (y):", "50");
        txtL = crearCampo(panelFormulario, "Capacidad máxima del sistema (L):", "5000");

        JPanel panelBotones = new JPanel(new GridLayout(1, 2, 10, 0));
        panelBotones.setBorder(new EmptyBorder(10, 0, 5, 0));

        JButton btnCalcular = new JButton("Analizar");
        btnCalcular.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCalcular.setBackground(new Color(34, 139, 34));
        btnCalcular.setForeground(Color.black);
        btnCalcular.setFocusPainted(false);
        btnCalcular.addActionListener(e -> ejecutarAnalisis());

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.setForeground(Color.black);
        btnLimpiar.addActionListener(e -> limpiarCampos());

        panelBotones.add(btnCalcular);
        panelBotones.add(btnLimpiar);

        panelIzquierdo.add(panelFormulario, BorderLayout.CENTER);
        panelIzquierdo.add(panelBotones, BorderLayout.SOUTH);
        add(panelIzquierdo, BorderLayout.WEST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBorder(new EmptyBorder(10, 5, 10, 15));

        areaResultados = crearAreaTexto();
        areaOptimizacion = crearAreaTexto();
        areaInterpretacion = crearAreaTexto();

        modeloTablaBeneficio = new DefaultTableModel(new String[]{"Usuarios (x)", "Beneficio B(x)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        modeloTablaCrecimiento = new DefaultTableModel(new String[]{"Tiempo (t)", "Usuarios U(t)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable tablaBeneficio = new JTable(modeloTablaBeneficio);
        JTable tablaCrecimiento = new JTable(modeloTablaCrecimiento);
        estilizarTabla(tablaBeneficio);
        estilizarTabla(tablaCrecimiento);

        JPanel panelTablas = new JPanel(new GridLayout(1, 2, 15, 0));
        panelTablas.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollTB = new JScrollPane(tablaBeneficio);
        scrollTB.setBorder(BorderFactory.createTitledBorder("Evolución del Beneficio"));

        JScrollPane scrollTC = new JScrollPane(tablaCrecimiento);
        scrollTC.setBorder(BorderFactory.createTitledBorder("Evolución del Crecimiento (Cuadrático)"));

        panelTablas.add(scrollTB);
        panelTablas.add(scrollTC);

        panelGraficos = new PanelGraficos();

        tabs.addTab("1. Resultados y Cálculo", new JScrollPane(areaResultados));
        tabs.addTab("2. Optimización y Sensibilidad", new JScrollPane(areaOptimizacion));
        tabs.addTab("3. Tablas de Evolución", panelTablas);
        tabs.addTab("4. Interpretación y Conclusiones", new JScrollPane(areaInterpretacion));
        tabs.addTab("5. Gráficos", panelGraficos);

        add(tabs, BorderLayout.CENTER);
    }

    private JTextField crearCampo(JPanel panel, String etiqueta, String valorDefecto) {
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JTextField txt = new JTextField(valorDefecto);
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(lbl);
        panel.add(txt);
        return txt;
    }

    private JTextArea crearAreaTexto() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setMargin(new Insets(12, 15, 12, 15));
        area.setBackground(new Color(250, 251, 253));
        area.setText("Ingrese los parámetros a la izquierda y presione 'Analizar' para ver los resultados.");
        return area;
    }

    private void estilizarTabla(JTable tabla) {
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setRowHeight(25);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    private void limpiarCampos() {
        txtX.setText("");
        txtT.setText("");
        txtP.setText("");
        txtK.setText("");
        txtC.setText("");
        txtY.setText("");
        txtL.setText("");
        areaResultados.setText("");
        areaOptimizacion.setText("");
        areaInterpretacion.setText("");
        modeloTablaBeneficio.setRowCount(0);
        modeloTablaCrecimiento.setRowCount(0);
        panelGraficos.limpiar();
    }

    private void ejecutarAnalisis() {
        double x, t, p, k, c, y, L;

        try {
            x = Double.parseDouble(txtX.getText().trim());
            t = Double.parseDouble(txtT.getText().trim());
            p = Double.parseDouble(txtP.getText().trim());
            k = Double.parseDouble(txtK.getText().trim());
            c = Double.parseDouble(txtC.getText().trim());
            y = Double.parseDouble(txtY.getText().trim());
            L = Double.parseDouble(txtL.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Por favor, ingrese únicamente números válidos en todos los campos.",
                    "Error de entrada", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (x < 0 || t < 0 || y < 0 || p < 0 || k < 0 || c < 0 || L < 0) {
            JOptionPane.showMessageDialog(this,
                    "Se detectaron valores negativos. El cálculo continuará, pero pueden distorsionar el análisis.",
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
        }

        // Modelos de crecimiento
        double U_cuadratico = crecimientoUsuariosCuadratico(t, 0.5, 2, 10);
        double U_exponencial = crecimientoUsuariosExponencial(t, 100, 0.1);
        double U_logistico = crecimientoUsuariosLogistico(t, L, 0.5, 5);

        // Modelos de beneficio
        double beneficioBase = beneficio(x, p, k, c);
        double beneficioElast = beneficioElasticidad(x, p, k, c);
        double beneficioOpt = beneficioOptimizado(x, p, k, c, 0.8, 0.1);
        double beneficioMulti = funcionMultivariable(x, y, p, k);

        // Derivadas e integral
        Function1D beneficioFunc = (v) -> beneficio(v, p, k, c);
        double derivAnalitica = derivadaBeneficio(p, k);
        double derivNumerica = derivadaNumerica(beneficioFunc, x, 0.0001);
        double integralBeneficio = integralNumerica(beneficioFunc, 0, x, 100);

        StringBuilder sbRes = new StringBuilder();
        sbRes.append("=== MODELOS DE CRECIMIENTO ===\n");
        sbRes.append(String.format("  • Modelo Cuadrático:     U(t) = %s usuarios\n", df.format(U_cuadratico)));
        sbRes.append(String.format("  • Modelo Exponencial:    U(t) = %s usuarios\n", df.format(U_exponencial)));
        sbRes.append(String.format("  • Modelo Logístico:      U(t) = %s usuarios (Saturación: %.0f)\n\n", df.format(U_logistico), L));

        sbRes.append("=== ANÁLISIS DE BENEFICIO ===\n");
        sbRes.append(String.format("  • Beneficio Base:          B(x) = %s u.m.\n", df.format(beneficioBase)));
        sbRes.append(String.format("  • Beneficio (Elasticidad): %s u.m.\n", df.format(beneficioElast)));
        sbRes.append(String.format("  • Beneficio Optimizado:    %s u.m.\n", df.format(beneficioOpt)));
        sbRes.append(String.format("  • Beneficio Multivariable: %s u.m.\n\n", df.format(beneficioMulti)));

        sbRes.append("=== ANÁLISIS DIFERENCIAL E INTEGRAL ===\n");
        sbRes.append(String.format("  • Derivada Analítica:      B'(x) = %.4f\n", derivAnalitica));
        sbRes.append(String.format("  • Derivada Numérica:       B'(%.2f) = %.4f\n", x, derivNumerica));
        sbRes.append(String.format("  • Integral Definida:       ∫[0 a %.2f] B(x) dx = %.4f\n\n", x, integralBeneficio));

        sbRes.append(analisisPuntoEquilibrio(p, k, c, x * 2));
        areaResultados.setText(sbRes.toString());
        areaResultados.setCaretPosition(0);

        // OPTIMIZACIÓN Y SENSIBILIDAD
        StringBuilder sbOpt = new StringBuilder();
        sbOpt.append("=== OPTIMIZACIÓN DE BENEFICIO ===\n");
        sbOpt.append(optimizar(p, k)).append("\n");
        sbOpt.append(analizarPuntoCritico(x, y, p, k)).append("\n");
        sbOpt.append(analisisSensibilidad(x, p, k, c));
        areaOptimizacion.setText(sbOpt.toString());
        areaOptimizacion.setCaretPosition(0);

        // TABLAS DE EVOLUCIÓN
        modeloTablaBeneficio.setRowCount(0);
        modeloTablaCrecimiento.setRowCount(0);
        for (int i = 0; i < 10; i++) {
            double xi = (x / 10) * (i + 1);
            double ti = (t / 10) * (i + 1);
            modeloTablaBeneficio.addRow(new Object[]{df.format(xi), df.format(beneficio(xi, p, k, c))});
            modeloTablaCrecimiento.addRow(new Object[]{df.format(ti), df.format(crecimientoUsuariosCuadratico(ti, 0.5, 2, 10))});
        }

        // GRÁFICOS
        panelGraficos.actualizar(x, t, p, k, c, y, L);

        // INTERPRETACIÓN Y CONCLUSIONES
        StringBuilder sbInt = new StringBuilder();
        double eficiencia = (x != 0) ? (beneficioBase / x) : 0;
        double elasticidad = (eficiencia != 0) ? (derivNumerica / eficiencia) : 0;
        double puntoOptimo = (p - k) > 0 ? (c / (p - k)) : 0;

        sbInt.append("=== INTERPRETACIÓN Y RENDIMIENTO ===\n");
        sbInt.append(String.format("  • Elasticidad del beneficio: %.4f\n", elasticidad));
        if (elasticidad > 1) {
            sbInt.append("    -> El beneficio es elástico: un aumento en usuarios incrementa significativamente el beneficio.\n");
        } else if (elasticidad > 0) {
            sbInt.append("    -> El beneficio es inelástico: los cambios en usuarios tienen efecto limitado.\n");
        } else {
            sbInt.append("    -> Elasticidad negativa o nula: se requiere optimización urgente.\n");
        }

        sbInt.append(String.format("  • Punto óptimo teórico:      %.2f usuarios\n", puntoOptimo));
        sbInt.append(String.format("  • Eficiencia por usuario:    %.2f u.m./usuario\n\n", eficiencia));

        sbInt.append("=== RECOMENDACIONES ESTRATÉGICAS ===\n");
        if (p > k && derivNumerica > 0) {
            sbInt.append("  [ESCENARIO ÓPTIMO]\n");
            sbInt.append("  • El negocio es rentable y escalable.\n");
            sbInt.append("  • Se recomienda invertir en marketing para aumentar la base de usuarios.\n");
            sbInt.append("  • Considerar precios dinámicos para maximizar ingresos.\n");
            sbInt.append(String.format("  • Meta de usuarios sugerida: %.0f para optimizar beneficios.\n\n", puntoOptimo * 1.5));
        } else if (p < k) {
            sbInt.append("  [ESCENARIO CRÍTICO]\n");
            sbInt.append("  • Los costos superan los ingresos por usuario.\n");
            sbInt.append("  • Reducción de costos operativos mediante automatización.\n");
            sbInt.append("  • Evaluar estrategia de precios premium y economías de escala.\n\n");
        } else {
            sbInt.append("  [ESCENARIO DE EQUILIBRIO]\n");
            sbInt.append("  • Se recomienda diversificar fuentes de ingreso.\n");
            sbInt.append("  • Explorar modelos de suscripción y oportunidades de upselling.\n\n");
        }

        sbInt.append("=== COMPARACIÓN DE MODELOS ===\n");
        sbInt.append(String.format("  • Diferencia Cuadrático vs Logístico:  %.2f\n", Math.abs(U_cuadratico - U_logistico)));
        sbInt.append(String.format("  • Diferencia Exponencial vs Logístico: %.2f\n", Math.abs(U_exponencial - U_logistico)));
        if (beneficioBase != 0) {
            sbInt.append(String.format("  • Variación Beneficio Optimizado:      %.2f%%\n\n",
                    ((beneficioOpt - beneficioBase) / beneficioBase) * 100));
        } else {
            sbInt.append("  • Variación Beneficio Optimizado:      N/A (Beneficio base es 0)\n\n");
        }

        sbInt.append("=== CONCLUSIONES ===\n");
        sbInt.append(String.format("  1. Crecimiento actual:   %.2f usuarios (proyección: %s)\n", x, U_logistico > x ? "creciente" : "estable"));
        sbInt.append(String.format("  2. Rentabilidad:         %s (B(x) = %.2f)\n", beneficioBase > 0 ? "positiva" : "negativa", beneficioBase));
        sbInt.append(String.format("  3. Eficiencia operativa: %.1f%%\n", (derivNumerica > 0 && eficiencia != 0) ? (derivNumerica / eficiencia) * 100 : 0));
        sbInt.append(String.format("  4. Capacidad inversión:  %.2f u.m.\n\n", beneficioBase * 0.2));

        sbInt.append("RECOMENDACIÓN FINAL:\n  ");
        if (beneficioBase > 0 && derivNumerica > 0) {
            sbInt.append("El sistema es viable y escalable. Se recomienda expansión controlada.");
        } else if (beneficioBase > 0 && derivNumerica < 0) {
            sbInt.append("El sistema es rentable pero requiere optimización para mantener crecimiento.");
        } else {
            sbInt.append("Se requiere reestructuración del modelo de negocio. Consultar estrategias alternativas.");
        }

        areaInterpretacion.setText(sbInt.toString());
        areaInterpretacion.setCaretPosition(0);
    }

    // MODELOS MATEMÁTICOS
    public static double crecimientoUsuariosLogistico(double t, double L, double k, double t0) {
        return L / (1 + Math.exp(-k * (t - t0)));
    }

    public static double crecimientoUsuariosCuadratico(double t, double a, double b, double c) {
        return a * Math.pow(t, 2) + b * t + c;
    }

    public static double crecimientoUsuariosExponencial(double t, double a, double b) {
        return a * Math.exp(b * t);
    }

    public static double costos(double x, double k, double c) {
        return k * x + c;
    }

    public static double costosEconomiasEscala(double x, double k, double c, double alpha) {
        return k * Math.pow(x, alpha) + c;
    }

    public static double ingresos(double x, double p) {
        return p * x;
    }

    public static double ingresosElasticidad(double x, double p, double epsilon) {
        return p * Math.pow(x, 1 - epsilon);
    }

    public static double beneficio(double x, double p, double k, double c) {
        return ingresos(x, p) - costos(x, k, c);
    }

    public static double beneficioOptimizado(double x, double p, double k, double c, double alpha, double epsilon) {
        return ingresosElasticidad(x, p, epsilon) - costosEconomiasEscala(x, k, c, alpha);
    }

    public static double beneficioElasticidad(double x, double p, double k, double c) {
        return (p - k) * x - c + Math.sin(x) * 0.1;
    }

    public static double funcionMultivariable(double x, double y, double p, double k) {
        double ingresos = p * x * Math.log(y + 1);
        double costos = k * y + 0.5 * x;
        return ingresos - costos;
    }

    public static double derivadaBeneficio(double p, double k) {
        return p - k;
    }

    public static double derivadaParcialX(double x, double y, double p, double k) {
        return p * Math.log(y + 1) - 0.5;
    }

    public static double derivadaParcialY(double x, double y, double p, double k) {
        return (p * x) / (y + 1) - k;
    }

    // ANÁLISIS
    interface Function1D {
        double evaluate(double x);
    }

    public static double derivadaNumerica(Function1D f, double x, double h) {
        return (f.evaluate(x + h) - f.evaluate(x - h)) / (2 * h);
    }

    public static double integralNumerica(Function1D f, double a, double b, int n) {
        if (n % 2 != 0) n++;
        double h = (b - a) / n;
        double sum = f.evaluate(a) + f.evaluate(b);

        for (int i = 1; i < n; i++) {
            if (i % 2 == 0) {
                sum += 2 * f.evaluate(a + i * h);
            } else {
                sum += 4 * f.evaluate(a + i * h);
            }
        }
        return (h / 3) * sum;
    }

    public static double newtonRaphson(Function1D f, double x0, double tolerancia, int maxIteraciones) {
        double x = x0;
        for (int i = 0; i < maxIteraciones; i++) {
            double fx = f.evaluate(x);
            double fpx = derivadaNumerica(f, x, 0.0001);
            if (Math.abs(fpx) < 1e-10) break;
            double xNuevo = x - fx / fpx;
            if (Math.abs(xNuevo - x) < tolerancia) return xNuevo;
            x = xNuevo;
        }
        return x;
    }

    public static String optimizar(double p, double k) {
        if (p == k) {
            return "  • El beneficio es constante. No hay punto óptimo.\n";
        } else if (p > k) {
            return "  • El beneficio crece con el número de usuarios.\n" +
                    "  • Se recomienda aumentar la base de usuarios para maximizar beneficios.\n";
        } else {
            return "  • El beneficio decrece con el número de usuarios.\n" +
                    "  • Se recomienda reducir costos o aumentar el precio por usuario.\n";
        }
    }

    public static String analizarPuntoCritico(double x, double y, double p, double k) {
        double fx = derivadaParcialX(x, y, p, k);
        double fy = derivadaParcialY(x, y, p, k);
        double fxx = -0.5;
        double fyy = -(p * x) / Math.pow(y + 1, 2);
        double fxy = p / (y + 1);

        StringBuilder sb = new StringBuilder();
        sb.append("=== ANÁLISIS DE PUNTO CRÍTICO MULTIVARIABLE ===\n");
        sb.append(String.format("  fx = %.4f, fy = %.4f\n", fx, fy));

        if (Math.abs(fx) < 0.0001 && Math.abs(fy) < 0.0001) {
            sb.append("  • Punto crítico encontrado.\n");
            double determinante = fxx * fyy - fxy * fxy;
            sb.append(String.format("  • Determinante de la matriz Hessiana: %.4f\n", determinante));

            if (determinante > 0 && fxx < 0) sb.append("  • Clasificación: Máximo local.\n");
            else if (determinante > 0 && fxx > 0) sb.append("  • Clasificación: Mínimo local.\n");
            else if (determinante < 0) sb.append("  • Clasificación: Punto silla.\n");
            else sb.append("  • Clasificación: Prueba inconclusa.\n");
        } else {
            sb.append("  • No se encuentra en un punto crítico.\n");
            sb.append("  • Para optimizar, se recomienda ajustar los parámetros.\n");
        }
        return sb.toString();
    }

    public static String analisisSensibilidad(double x, double p, double k, double c) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ANÁLISIS DE SENSIBILIDAD ===\n");
        double[][] variaciones = {{0.9, 1.1}, {0.8, 1.2}, {0.7, 1.3}};
        double beneficioBase = beneficio(x, p, k, c);

        for (double[] variacion : variaciones) {
            double pVar = p * variacion[0];
            double kVar = k * variacion[1];
            double beneficioVar = beneficio(x, pVar, kVar, c);
            double cambio = (beneficioBase != 0) ? ((beneficioVar - beneficioBase) / beneficioBase) * 100 : 0;

            sb.append(String.format("  • Precio -%.0f%%, Costo +%.0f%%: Beneficio = %.2f (Cambio: %+.2f%%)\n",
                    (1 - variacion[0]) * 100, (variacion[1] - 1) * 100, beneficioVar, cambio));
        }
        return sb.toString();
    }

    public static String analisisPuntoEquilibrio(double p, double k, double c, double xMax) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ANÁLISIS DE PUNTO DE EQUILIBRIO ===\n");
        Function1D beneficioFunc = (x) -> beneficio(x, p, k, c);

        try {
            double raiz = newtonRaphson(beneficioFunc, xMax / 2, 1e-6, 100);
            if (raiz > 0 && raiz < xMax) {
                sb.append(String.format("  • Punto de equilibrio encontrado en x = %.2f usuarios\n", raiz));
                sb.append(String.format("  • Beneficio en equilibrio: %.2f u.m.\n", beneficioFunc.evaluate(raiz)));
            } else {
                sb.append("  • No se encontró punto de equilibrio en el rango especificado.\n");
            }
        } catch (Exception e) {
            sb.append("  • Error en el cálculo del punto de equilibrio.\n");
        }
        return sb.toString();
    }

    // =====================================================================
    // PESTAÑA DE GRÁFICOS
    // =====================================================================
    static class PanelGraficos extends JPanel {

        private static final int PUNTOS = 80;
        private static final Color[] COLORES = {
                new Color(30, 58, 95), new Color(34, 139, 34), new Color(200, 50, 50),
                new Color(255, 140, 0), new Color(150, 60, 160)
        };

        private final JComboBox<String> selector = new JComboBox<>(new String[]{
                "Ingresos, costos y beneficio",
                "Modelos de crecimiento de usuarios",
                "Beneficio: base vs elasticidad vs optimizado",
                "Beneficio multivariable vs usuarios (y fijo)",
                "Beneficio multivariable vs inversión (x fijo)",
                "Beneficio e integral acumulada",
                "Derivadas parciales vs inversión",
                "Sensibilidad precio / costo"
        });
        private final Lienzo lienzo = new Lienzo();

        private double x, t, p, k, c, y, L;
        private boolean hayDatos = false;

        PanelGraficos() {
            setLayout(new BorderLayout(0, 8));
            setBorder(new EmptyBorder(10, 10, 10, 10));

            JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JLabel lbl = new JLabel("Cálculo a graficar:");
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            selector.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            arriba.add(lbl);
            arriba.add(selector);

            add(arriba, BorderLayout.NORTH);
            add(lienzo, BorderLayout.CENTER);

            selector.addActionListener(e -> redibujar());
        }

        void actualizar(double x, double t, double p, double k, double c, double y, double L) {
            this.x = x;
            this.t = t;
            this.p = p;
            this.k = k;
            this.c = c;
            this.y = y;
            this.L = L;
            hayDatos = true;
            redibujar();
        }

        void limpiar() {
            hayDatos = false;
            lienzo.reiniciar("", "", "");
            lienzo.repaint();
        }

        // Evalúa f en PUNTOS+1 puntos del intervalo [a, b]
        private double[][] muestrear(DoubleUnaryOperator f, double a, double b) {
            double[] xs = new double[PUNTOS + 1];
            double[] ys = new double[PUNTOS + 1];
            for (int i = 0; i <= PUNTOS; i++) {
                xs[i] = a + (b - a) * i / PUNTOS;
                ys[i] = f.applyAsDouble(xs[i]);
            }
            return new double[][]{xs, ys};
        }

        private void serie(String nombre, int color, double[][] d) {
            lienzo.agregarSerie(nombre, COLORES[color % COLORES.length], d[0], d[1]);
        }

        private void redibujar() {
            if (!hayDatos) return;
            double xMax = x > 0 ? x * 2 : 100;
            double yMax = y > 0 ? y * 3 : 100;
            double tMax = t > 0 ? Math.max(t * 1.5, 10) : 15;

            switch (selector.getSelectedIndex()) {
                case 0:
                    lienzo.reiniciar("Ingresos, costos y beneficio", "Usuarios (x)", "u.m.");
                    serie("Ingresos", 1, muestrear(v -> ingresos(v, p), 0, xMax));
                    serie("Costos", 2, muestrear(v -> costos(v, k, c), 0, xMax));
                    serie("Beneficio", 0, muestrear(v -> beneficio(v, p, k, c), 0, xMax));
                    if (p > k) {
                        double xEq = c / (p - k);
                        if (xEq <= xMax) lienzo.agregarMarcador(xEq, ingresos(xEq, p), "Equilibrio");
                    }
                    break;

                case 1:
                    lienzo.reiniciar("Modelos de crecimiento de usuarios", "Tiempo (t)", "Usuarios");
                    serie("Cuadrático", 3, muestrear(v -> crecimientoUsuariosCuadratico(v, 0.5, 2, 10), 0, tMax));
                    serie("Exponencial", 2, muestrear(v -> crecimientoUsuariosExponencial(v, 100, 0.1), 0, tMax));
                    serie("Logístico", 0, muestrear(v -> crecimientoUsuariosLogistico(v, L, 0.5, 5), 0, tMax));
                    break;

                case 2:
                    lienzo.reiniciar("Comparación de modelos de beneficio", "Usuarios (x)", "u.m.");
                    serie("Base", 0, muestrear(v -> beneficio(v, p, k, c), 0, xMax));
                    serie("Elasticidad", 1, muestrear(v -> beneficioElasticidad(v, p, k, c), 0, xMax));
                    serie("Optimizado", 3, muestrear(v -> beneficioOptimizado(v, p, k, c, 0.8, 0.1), 0, xMax));
                    break;

                case 3:
                    lienzo.reiniciar("Beneficio multivariable B(x, y) con y fijo", "Usuarios (x)", "u.m.");
                    serie("B(x, y)", 4, muestrear(v -> funcionMultivariable(v, y, p, k), 0, xMax));
                    break;

                case 4:
                    lienzo.reiniciar("Beneficio multivariable B(x, y) con x fijo", "Inversión (y)", "u.m.");
                    serie("B(x, y)", 4, muestrear(v -> funcionMultivariable(x, v, p, k), 0, yMax));
                    break;

                case 5:
                    lienzo.reiniciar("Beneficio e integral acumulada", "Usuarios (x)", "u.m.");
                    serie("B(x)", 0, muestrear(v -> beneficio(v, p, k, c), 0, xMax));
                    serie("Integral de 0 a x", 3, muestrear(
                            v -> integralNumerica(w -> beneficio(w, p, k, c), 0, v, 100), 0, xMax));
                    break;

                case 6:
                    lienzo.reiniciar("Derivadas parciales de B(x, y)", "Inversión (y)", "Valor");
                    serie("dB/dx", 1, muestrear(v -> derivadaParcialX(x, v, p, k), 0, yMax));
                    serie("dB/dy", 2, muestrear(v -> derivadaParcialY(x, v, p, k), 0, yMax));
                    break;

                case 7:
                    lienzo.reiniciar("Sensibilidad del beneficio", "Usuarios (x)", "u.m.");
                    double[][] var = {{1.0, 1.0}, {0.9, 1.1}, {0.8, 1.2}, {0.7, 1.3}};
                    for (int i = 0; i < var.length; i++) {
                        final double fp = var[i][0], fk = var[i][1];
                        String nombre = (i == 0) ? "Base"
                                : String.format("P-%.0f%% / C+%.0f%%", (1 - fp) * 100, (fk - 1) * 100);
                        serie(nombre, i, muestrear(v -> beneficio(v, p * fp, k * fk, c), 0, xMax));
                    }
                    break;
            }
            lienzo.repaint();
        }

        // ---------------------- Lienzo de dibujo ----------------------
        private static class Serie {
            String nombre;
            Color color;
            double[] xs, ys;
        }

        private static class Marcador {
            double x, y;
            String texto;
        }

        private static class Lienzo extends JPanel {
            private String titulo = "", ejeX = "", ejeY = "";
            private final ArrayList<Serie> series = new ArrayList<>();
            private final ArrayList<Marcador> marcadores = new ArrayList<>();

            Lienzo() {
                setBackground(Color.WHITE);
                setBorder(BorderFactory.createLineBorder(new Color(210, 215, 225)));
            }

            void reiniciar(String titulo, String ejeX, String ejeY) {
                this.titulo = titulo;
                this.ejeX = ejeX;
                this.ejeY = ejeY;
                series.clear();
                marcadores.clear();
            }

            void agregarSerie(String nombre, Color color, double[] xs, double[] ys) {
                Serie s = new Serie();
                s.nombre = nombre;
                s.color = color;
                s.xs = xs;
                s.ys = ys;
                series.add(s);
            }

            void agregarMarcador(double x, double y, String texto) {
                Marcador m = new Marcador();
                m.x = x;
                m.y = y;
                m.texto = texto;
                marcadores.add(m);
            }

            private static String fmt(double v) {
                double a = Math.abs(v);
                if (a >= 1e6) return String.format("%.1fM", v / 1e6);
                if (a >= 1e3) return String.format("%.1fk", v / 1e3);
                return String.format("%.1f", v);
            }

            @Override
            protected void paintComponent(Graphics g0) {
                super.paintComponent(g0);
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();

                g.setFont(new Font("Segoe UI", Font.BOLD, 15));
                g.setColor(new Color(30, 58, 95));
                g.drawString(titulo, 15, 24);

                if (series.isEmpty()) {
                    g.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                    g.setColor(Color.GRAY);
                    g.drawString("Presione 'Analizar' para generar el gráfico.", 15, h / 2);
                    g.dispose();
                    return;
                }

                int ml = 75, mr = 25, mt = 45, mb = 50;
                int pw = w - ml - mr, ph = h - mt - mb;
                if (pw <= 0 || ph <= 0) {
                    g.dispose();
                    return;
                }

                double xMin = Double.MAX_VALUE, xMax = -Double.MAX_VALUE;
                double yMin = 0, yMax = 0;
                for (Serie s : series) {
                    for (int i = 0; i < s.xs.length; i++) {
                        if (!Double.isFinite(s.ys[i])) continue;
                        xMin = Math.min(xMin, s.xs[i]);
                        xMax = Math.max(xMax, s.xs[i]);
                        yMin = Math.min(yMin, s.ys[i]);
                        yMax = Math.max(yMax, s.ys[i]);
                    }
                }
                if (xMax <= xMin) xMax = xMin + 1;
                if (yMax <= yMin) yMax = yMin + 1;
                double margen = (yMax - yMin) * 0.05;
                yMax += margen;
                if (yMin < 0) yMin -= margen;

                // Cuadrícula y etiquetas de ejes
                g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                int div = 5;
                for (int i = 0; i <= div; i++) {
                    int py = mt + ph - (int) (ph * i / (double) div);
                    g.setColor(new Color(230, 233, 240));
                    g.drawLine(ml, py, ml + pw, py);
                    g.setColor(Color.DARK_GRAY);
                    String etqY = fmt(yMin + (yMax - yMin) * i / div);
                    g.drawString(etqY, ml - 8 - g.getFontMetrics().stringWidth(etqY), py + 4);

                    int px = ml + (int) (pw * i / (double) div);
                    g.setColor(new Color(230, 233, 240));
                    g.drawLine(px, mt, px, mt + ph);
                    g.setColor(Color.DARK_GRAY);
                    String etqX = fmt(xMin + (xMax - xMin) * i / div);
                    g.drawString(etqX, px - g.getFontMetrics().stringWidth(etqX) / 2, mt + ph + 16);
                }
                g.setColor(Color.DARK_GRAY);
                g.drawRect(ml, mt, pw, ph);

                // Línea del cero
                if (yMin < 0 && yMax > 0) {
                    int y0 = mt + ph - (int) (ph * (0 - yMin) / (yMax - yMin));
                    g.setColor(new Color(100, 100, 100));
                    g.drawLine(ml, y0, ml + pw, y0);
                }

                // Nombres de ejes
                g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g.setColor(Color.DARK_GRAY);
                g.drawString(ejeX, ml + pw / 2 - g.getFontMetrics().stringWidth(ejeX) / 2, h - 10);
                g.drawString(ejeY, 10, mt - 10);

                // Curvas (recortadas al área del gráfico)
                g.setClip(ml, mt, pw + 1, ph + 1);
                g.setStroke(new BasicStroke(2.2f));
                for (Serie s : series) {
                    Path2D.Double path = new Path2D.Double();
                    boolean primero = true;
                    for (int i = 0; i < s.xs.length; i++) {
                        if (!Double.isFinite(s.ys[i])) continue;
                        double px = ml + pw * (s.xs[i] - xMin) / (xMax - xMin);
                        double py = mt + ph - ph * (s.ys[i] - yMin) / (yMax - yMin);
                        if (primero) {
                            path.moveTo(px, py);
                            primero = false;
                        } else {
                            path.lineTo(px, py);
                        }
                    }
                    g.setColor(s.color);
                    g.draw(path);
                }
                g.setClip(null);

                // Marcadores
                for (Marcador m : marcadores) {
                    int px = ml + (int) (pw * (m.x - xMin) / (xMax - xMin));
                    int py = mt + ph - (int) (ph * (m.y - yMin) / (yMax - yMin));
                    g.setColor(Color.BLACK);
                    g.fillOval(px - 4, py - 4, 8, 8);
                    g.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    g.drawString(m.texto + " (x = " + fmt(m.x) + ")", Math.min(px + 8, w - 150), py - 8);
                }

                // Leyenda
                g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                int lx = ml + 12, ly = mt + 18;
                for (Serie s : series) {
                    g.setColor(s.color);
                    g.fillRect(lx, ly - 9, 16, 4);
                    g.setColor(Color.DARK_GRAY);
                    g.drawString(s.nombre, lx + 22, ly);
                    ly += 17;
                }
                g.dispose();
            }
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new MainEdited1().setVisible(true));
    }
}