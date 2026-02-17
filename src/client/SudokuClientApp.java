package client;

import common.SudokuService;
import server.SudokuServer;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class SudokuClientApp extends JFrame {
    private final SudokuService sudokuService;
    private final JTable table;
    private final JLabel statusLabel;
    private DefaultTableModel tableModel;
    private int currentSize = 0;
    private boolean[][] errorMatrix;

    public SudokuClientApp(SudokuService sudokuService) {
        this.sudokuService = sudokuService;

        setTitle("Generador Sudoku");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));

        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(30, 10, 30, 10));

        JButton btn4x4 = new JButton("4x4");
        JButton btn9x9 = new JButton("9x9");
        JButton btn16x16 = new JButton("16x16");
        JButton btnSalir = new JButton("Salir");

        JButton btnValidar = new JButton("Validar matriz actual");

        Font buttonFont = new Font("SansSerif", Font.BOLD, 15);
        btn4x4.setFont(buttonFont);
        btn9x9.setFont(buttonFont);
        btn16x16.setFont(buttonFont);
        btnSalir.setFont(buttonFont);

        btnValidar.setFont(buttonFont);

        Dimension btnSize = new Dimension(90, 36);
        btn4x4.setMaximumSize(btnSize);
        btn9x9.setMaximumSize(btnSize);
        btn16x16.setMaximumSize(btnSize);
        btnSalir.setMaximumSize(btnSize);

        btnValidar.setMaximumSize(btnSize);

        btn4x4.setAlignmentX(Component.RIGHT_ALIGNMENT);
        btn9x9.setAlignmentX(Component.RIGHT_ALIGNMENT);
        btn16x16.setAlignmentX(Component.RIGHT_ALIGNMENT);
        btnSalir.setAlignmentX(Component.RIGHT_ALIGNMENT);

        btnValidar.setAlignmentX(Component.RIGHT_ALIGNMENT);

        menuPanel.add(btn4x4);
        menuPanel.add(Box.createVerticalStrut(18));
        menuPanel.add(btn9x9);
        menuPanel.add(Box.createVerticalStrut(18));
        menuPanel.add(btn16x16);
        menuPanel.add(Box.createVerticalStrut(36));
        menuPanel.add(btnSalir);

        menuPanel.add(Box.createVerticalStrut(18));
        menuPanel.add(btnValidar);

        table = new JTable();
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowHeight(28);
        table.setFont(new Font("Monospaced", Font.BOLD, 14));
        table.setEnabled(true);
        table.setCellSelectionEnabled(true);
        table.setRowSelectionAllowed(true);
        table.setColumnSelectionAllowed(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setResizingAllowed(false);
        table.setFocusable(true);
        // Bordes anchos y errores para el sudoku
        TableCellRenderer sudokuRenderer = new SudokuBlockCellRenderer();
        table.setDefaultRenderer(Object.class, sudokuRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);

        statusLabel = new JLabel("Seleccione una opcion del menu para generar un Sudoku.", SwingConstants.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));

        add(statusLabel, BorderLayout.SOUTH);
        add(menuPanel, BorderLayout.EAST);

        btn4x4.addActionListener(e -> cargarSudoku(4));
        btn9x9.addActionListener(e -> cargarSudoku(9));
        btn16x16.addActionListener(e -> cargarSudoku(16));
        btnSalir.addActionListener(e -> System.exit(0));

        btnValidar.addActionListener(e -> validarMatrizActual());

    }

    private void cargarSudoku(int size) {
        try {
            int[][] matriz;
            if (size == 4) {
                matriz = sudokuService.generarSudoku4x4();
            } else if (size == 9) {
                matriz = sudokuService.generarSudoku9x9();
            } else {
                matriz = sudokuService.generarSudoku16x16();
            }
            mostrarMatrizEditable(matriz);
            statusLabel.setText("Sudoku " + size + "x" + size + " generado correctamente. Puede editar y validar.");
        } catch (Exception ex) {
            statusLabel.setText("Error al consultar el servidor.");
            JOptionPane.showMessageDialog(this,
                    "No se pudo obtener la matriz desde el servidor.\n" + ex.getMessage(),
                    "Error de comunicacion",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarMatrizEditable(int[][] matriz) {
        int n = matriz.length;
        currentSize = n;
        errorMatrix = new boolean[n][n];
        String[] columnNames = new String[n];
        for (int c = 0; c < n; c++) columnNames[c] = "";
        String[][] data = new String[n][n];
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                data[r][c] = formatearCelda(matriz[r][c]);
            }
        }
        tableModel = new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return true;
            }
        };
        table.setModel(tableModel);
        int cellSize = n == 16 ? 28 : (n == 9 ? 38 : 48);
        for (int c = 0; c < n; c++) {
            table.getColumnModel().getColumn(c).setPreferredWidth(cellSize);
        }
        table.setRowHeight(cellSize);
        table.setPreferredScrollableViewportSize(new Dimension(n * cellSize, n * cellSize));
        table.getTableHeader().setVisible(false);
        table.repaint();
    }

    private void validarMatrizActual() {
        if (tableModel == null) return;
        int n = tableModel.getRowCount();
        int[][] matriz = new int[n][n];
        errorMatrix = new boolean[n][n];
        boolean errorEntrada = false;
        StringBuilder errores = new StringBuilder();
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                String txt = ((String) tableModel.getValueAt(r, c)).trim();
                if (txt.isEmpty()) {
                    errorMatrix[r][c] = true;
                    errorEntrada = true;
                    errores.append("Celda vacia en (" + (r+1) + "," + (c+1) + ")\n");
                    continue;
                }
                int val;
                try {
                    if (n == 16 && txt.length() == 1 && Character.isLetter(txt.charAt(0))) {
                        char ch = Character.toUpperCase(txt.charAt(0));
                        if (ch >= 'A' && ch <= 'G') val = 10 + (ch - 'A');
                        else throw new NumberFormatException("Letra invalida en (" + (r+1) + "," + (c+1) + ")");
                    } else {
                        val = Integer.parseInt(txt);
                    }
                    matriz[r][c] = val;
                } catch (NumberFormatException ex) {
                    errorMatrix[r][c] = true;
                    errorEntrada = true;
                    errores.append("Valor invalido en (" + (r+1) + "," + (c+1) + "): " + txt + "\n");
                }
            }
        }
        if (errorEntrada) {
            statusLabel.setText("Corrija los errores de entrada.\n" + errores.toString().replace("\n", " "));
            table.repaint();
            return;
        }
        try {
            boolean esValida = sudokuService.validarSolucionSudoku(matriz);
            if (esValida) {
                statusLabel.setText("La matriz es una solucion valida de Sudoku.");
                for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) errorMatrix[r][c] = false;
            } else {
                statusLabel.setText("La matriz NO es una solucion valida de Sudoku. Revise filas, columnas y bloques.");
                for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) errorMatrix[r][c] = true;
            }
            table.repaint();
        } catch (Exception ex) {
            statusLabel.setText("Error al validar la matriz en el servidor: " + ex.getMessage());
        }
    }

    private void mostrarMatriz(int[][] matriz) {
        int n = matriz.length;
        String[] columnNames = new String[n];
        for (int c = 0; c < n; c++) {
            columnNames[c] = "";
        }

        String[][] data = new String[n][n];
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                data[r][c] = formatearCelda(matriz[r][c]);
            }
        }

        DefaultTableModel model = new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setModel(model);

        int cellSize = n == 16 ? 28 : (n == 9 ? 38 : 48);
        for (int c = 0; c < n; c++) {
            table.getColumnModel().getColumn(c).setPreferredWidth(cellSize);
        }
        table.setRowHeight(cellSize);
        table.setPreferredScrollableViewportSize(new Dimension(n * cellSize, n * cellSize));
        table.getTableHeader().setVisible(false);
    }

    private class SudokuBlockCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            int n = table.getRowCount();
            int base = (n == 4) ? 2 : (n == 9) ? 3 : (n == 16) ? 4 : 1;
            int thick = 3;
            int thin = 1;
            int left = (column % base == 0) ? thick : thin;
            int right = (column == n - 1) ? thick : ((column + 1) % base == 0 ? thick : thin);
            int top = (row % base == 0) ? thick : thin;
            int bottom = (row == n - 1) ? thick : ((row + 1) % base == 0 ? thick : thin);
            ((JComponent) c)
                    .setBorder(BorderFactory.createMatteBorder(top, left, bottom, right, new Color(34, 45, 65)));
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Monospaced", Font.BOLD, n == 16 ? 12 : 16));
            // Resaltar errores
            if (errorMatrix != null && row < errorMatrix.length && column < errorMatrix[row].length && errorMatrix[row][column]) {
                setBackground(new Color(255, 180, 180));
            } else {
                setBackground(Color.WHITE);
            }
            setForeground(new Color(34, 45, 65));
            return c;
        }
    }

    private String formatearCelda(int valor) {
        if (valor <= 9) {
            return String.valueOf(valor);
        }
        return String.valueOf((char) ('A' + (valor - 10)));
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            SudokuService service = (SudokuService) registry.lookup(SudokuServer.SERVICE_NAME);

            SwingUtilities.invokeLater(() -> {
                SudokuClientApp app = new SudokuClientApp(service);
                app.setVisible(true);
            });
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo conectar con el servidor en localhost:1099.\n" + e.getMessage(),
                    "Error de inicio",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
