
/*
 * Copyright (c) 1995, 2008, Oracle and/or its affiliates. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *   - Redistributions of source code must retain the above copyright
 *     notice, this list of conditions and the following disclaimer.
 *
 *   - Redistributions in binary form must reproduce the above copyright
 *     notice, this list of conditions and the following disclaimer in the
 *     documentation and/or other materials provided with the distribution.
 *
 *   - Neither the name of Oracle or the names of its
 *     contributors may be used to endorse or promote products derived
 *     from this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS
 * IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR
 * PURPOSE ARE DISCLAIMED.  IN NO EVENT SHALL THE COPYRIGHT OWNER OR
 * CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL,
 * EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO,
 * PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF
 * LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING
 * NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package ui;

import model.Risk;
import model.RiskRegister;
import persistence.JsonReader;
import persistence.JsonWriter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

import java.awt.*;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import java.awt.event.ActionListener;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import model.Event;
import model.EventLog;

/**
 * Graphical user interface for the Risk Register application.
 * Allows users to view, add, update, close, remove, save, and load risks.
 */
@ExcludeFromJacocoGeneratedReport
public class RiskAppGui extends JFrame {

    private static final String JSON_STORE = "./data/riskregister.json";

    private RiskRegister register;
    private JsonWriter jsonWriter;
    private JsonReader jsonReader;

    private JTable riskTable;
    private DefaultTableModel tableModel;

    private JTextField idField;
    private JTextField titleField;
    private JTextField categoryField;
    private JSpinner likelihoodSpinner;
    private JSpinner impactSpinner;

    private JLabel statusLabel;
    private RiskMatrixPanel matrixPanel;

    // EFFECTS: initializes the risk register GUI, sets up persistence objects,
    //          builds all interface components, refreshes the displayed data,
    //          and makes the window visible
    public RiskAppGui() {
        register = new RiskRegister("First Register");
        jsonWriter = new JsonWriter(JSON_STORE);
        jsonReader = new JsonReader(JSON_STORE);

        initializeFrame();
        buildMenuBar();
        buildContent();
        refreshView();

        setVisible(true);
    }

    
    // MODIFIES: this
    // EFFECTS: initializes the main frame properties including title,
    //          close operation, size, location, and layout
    private void initializeFrame() {
        setTitle("Risk Register");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                printEventLog();
                dispose();
                System.exit(0);
            }
        });
    }

    // MODIFIES: this
    // EFFECTS: creates the menu bar and installs file menu actions
    //          for loading, saving, and exiting the application
    private void buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");

        JMenuItem loadItem = new JMenuItem("Load");
        loadItem.addActionListener(e -> loadRiskRegister());

        JMenuItem saveItem = new JMenuItem("Save");
        saveItem.addActionListener(e -> saveRiskRegister());

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> {
            printEventLog();
            dispose();
            System.exit(0);
        });

        fileMenu.add(loadItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    // EFFECTS: prints all events currently in the event log to the console
    private void printEventLog() {
        EventLog eventLog = EventLog.getInstance();

        for (Event next : eventLog) {
            System.out.println(next.toString());
        }
    }

    // MODIFIES: this
    // EFFECTS: builds and adds the top, center, and bottom panels
    //          to the frame
    private void buildContent() {
        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);
    }

    // EFFECTS: creates and returns the top panel containing the
    //          application title and subtitle
    private JPanel buildTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel titleLabel = new JLabel("Risk Register");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));

        JLabel subtitleLabel = new JLabel("Manage project risks, priorities, and status");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);

        topPanel.add(textPanel, BorderLayout.WEST);
        return topPanel;
    }

    // MODIFIES: this
    // EFFECTS: creates and returns the center split pane containing
    //          the risk table on the left and the form and buttons
    //          panel on the right
    private JSplitPane buildCenterPanel() {
        JScrollPane tableScrollPane = buildRiskTablePane();
        JPanel rightPanel = buildFormAndButtonsPanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScrollPane, rightPanel);
        splitPane.setOneTouchExpandable(true);
        splitPane.setDividerLocation(580);

        Dimension minimumSize = new Dimension(200, 200);
        tableScrollPane.setMinimumSize(minimumSize);
        rightPanel.setMinimumSize(minimumSize);

        return splitPane;
    }

    // MODIFIES: this
    // EFFECTS: creates the non editable risk table, installs its selection
    //          listener, wraps it in a scroll pane, and returns that pane
    @ExcludeFromJacocoGeneratedReport
    private JScrollPane buildRiskTablePane() {
        String[] columns = {"ID", "Title", "Category", "Likelihood", "Impact", "Priority", "Status"};
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        riskTable = new JTable(tableModel);
        riskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        riskTable.setRowHeight(24);
        riskTable.getTableHeader().setReorderingAllowed(false);

        riskTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRiskIntoForm();
            }
        });

        JScrollPane scrollPane = new JScrollPane(riskTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Risks"));
        return scrollPane;
    }

    // MODIFIES: this
    // EFFECTS: creates and returns the right side panel containing
    //          the risk detail form and action buttons
    private JPanel buildFormAndButtonsPanel() {
        JPanel rightPanel = createRightPanel();
        JPanel formPanel = createFormPanel();
        JPanel buttonPanel = createButtonPanel();

        rightPanel.add(formPanel, BorderLayout.NORTH);
        rightPanel.add(buttonPanel, BorderLayout.CENTER);

        return rightPanel;
    }

    // EFFECTS: creates and returns the main right side panel
    private JPanel createRightPanel() {
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBorder(new EmptyBorder(0, 10, 0, 10));
        return rightPanel;
    }

    // MODIFIES: this
    // EFFECTS: creates and returns the form panel for risk details
    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Risk Details"));

        GridBagConstraints gbc = createFormConstraints();
        createFormFields();

        addFormRow(formPanel, gbc, 0, "ID:", idField);
        addFormRow(formPanel, gbc, 1, "Title:", titleField);
        addFormRow(formPanel, gbc, 2, "Category:", categoryField);
        addFormRow(formPanel, gbc, 3, "Likelihood:", likelihoodSpinner);
        addFormRow(formPanel, gbc, 4, "Impact:", impactSpinner);

        return formPanel;
    }

    // EFFECTS: creates and returns layout constraints for the form panel
    private GridBagConstraints createFormConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    // MODIFIES: this
    // EFFECTS: initializes all form input fields
    private void createFormFields() {
        idField = new JTextField();
        idField.setEditable(false);

        titleField = new JTextField();
        categoryField = new JTextField();
        
        likelihoodSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));
        impactSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));
    }

    // MODIFIES: panel
    // EFFECTS: adds one label and one input component to the given row
    //          of the form panel
    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row,
                            String labelText, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    // EFFECTS: creates and returns the action button panel
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Actions"));

        buttonPanel.add(createButton("Add Risk", e -> addRisk()));
        buttonPanel.add(createButton("Update Risk", e -> updateRisk()));
        buttonPanel.add(createButton("Close Risk", e -> closeRisk()));
        buttonPanel.add(createButton("Remove Risk", e -> removeRisk()));
        buttonPanel.add(createButton("Clear Form", e -> clearForm()));
        buttonPanel.add(createButton("Refresh", e -> refreshView()));

        return buttonPanel;
    }

    
    // EFFECTS: creates a button with the given label and action listener
    private JButton createButton(String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.addActionListener(listener);
        return button;
    }

    // MODIFIES: this
    // EFFECTS: creates and returns the bottom panel containing
    //          the visual risk matrix and the status label
    private JPanel buildBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.setBorder(new EmptyBorder(10, 12, 12, 12));

        matrixPanel = new RiskMatrixPanel();
        matrixPanel.setPreferredSize(new Dimension(900, 220));
        matrixPanel.setBorder(BorderFactory.createTitledBorder("Risk Matrix"));

        statusLabel = new JLabel("Ready.");
        statusLabel.setBorder(new EmptyBorder(4, 6, 4, 6));

        bottomPanel.add(matrixPanel, BorderLayout.CENTER);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);

        return bottomPanel;
    }

    
    // MODIFIES: this, register
    // EFFECTS: attempts to create and add a new risk using the values
    //          currently entered in the form; refreshes the display and
    //          updates the status message if successful; otherwise shows
    //          an error message
    private void addRisk() {
        String title = titleField.getText().trim();
        String category = categoryField.getText().trim();
        int likelihood = (Integer) likelihoodSpinner.getValue();
        int impact = (Integer) impactSpinner.getValue();

        try {
            Risk r = register.addRisk(title, category, likelihood, impact);
            refreshView();
            selectRiskInTable(r.getId());
            setStatus("Added risk: " + r.getTitle());
        } catch (IllegalArgumentException e) {
            setStatus("Error adding risk: " + e.getMessage());
            showError(e.getMessage());
        }
    }

    // MODIFIES: this, register
    // EFFECTS: updates the selected risk's likelihood and impact using
    //          the form values if a valid risk is selected; refreshes the
    //          display and status if successful; otherwise shows an error
    private void updateRisk() {
        Integer id = getSelectedRiskIdFromForm();
        if (id == null) {
            showError("Select a risk first.");
            return;
        }

        int likelihood = (Integer) likelihoodSpinner.getValue();
        int impact = (Integer) impactSpinner.getValue();

        try {
            boolean ok = register.updateRisk(id, likelihood, impact);
            if (ok) {
                refreshView();
                selectRiskInTable(id);
                setStatus("Updated risk ID " + id);
            } else {
                setStatus("Risk not found or already closed.");
                showError("Risk not found or already closed.");
            }
        } catch (IllegalArgumentException e) {
            setStatus("Error updating risk: " + e.getMessage());
            showError(e.getMessage());
        }
    }

    // MODIFIES: this, register
    // EFFECTS: closes the selected risk if possible, refreshes the display,
    //          clears the form, and updates the status label; otherwise
    //          shows an error message
    private void closeRisk() {
        Integer id = getSelectedRiskIdFromForm();
        if (id == null) {
            showError("Select a risk first.");
            return;
        }

        boolean ok = register.closeRisk(id);
        if (ok) {
            refreshView();
            clearForm();
            setStatus("Closed risk ID " + id);
        } else {
            setStatus("Risk not found or already closed.");
            showError("Risk not found or already closed.");
        }
    }

    // MODIFIES: this, register
    // EFFECTS: removes the selected risk if possible, refreshes the display,
    //          clears the form, and updates the status label; otherwise
    //          shows an error message
    private void removeRisk() {
        Integer id = getSelectedRiskIdFromForm();
        if (id == null) {
            showError("Select a risk first.");
            return;
        }

        try {
            Risk removed = register.removeRisk(id);
            refreshView();
            clearForm();
            setStatus("Removed risk: " + removed.getTitle());
        } catch (IllegalArgumentException e) {
            setStatus("Error removing risk: " + e.getMessage());
            showError(e.getMessage());
        }
    }

    // MODIFIES: this
    // EFFECTS: writes the current risk register to file and updates
    //          the status label if successful; otherwise shows an error
    private void saveRiskRegister() {
        try {
            jsonWriter.open();
            jsonWriter.write(register);
            jsonWriter.close();
            setStatus("Saved " + register.getName() + " to " + JSON_STORE);
        } catch (FileNotFoundException e) {
            setStatus("Unable to write to file: " + JSON_STORE);
            showError("Unable to write to file: " + JSON_STORE);
        }
    }

    // MODIFIES: this
    // EFFECTS: loads a risk register from file, replaces the current register,
    //          refreshes the display, clears the form, and updates the status
    //          label if successful; otherwise shows an error
    private void loadRiskRegister() {
        try {
            register = jsonReader.read();
            refreshView();
            clearForm();
            setStatus("Loaded " + register.getName() + " from " + JSON_STORE);
        } catch (IOException e) {
            setStatus("Unable to read from file: " + JSON_STORE);
            showError("Unable to read from file: " + JSON_STORE);
        }
    }

    // MODIFIES: this
    // EFFECTS: rebuilds the table contents using the current list of open risks,
    //          updates the matrix panel data, and repaints the matrix
    private void refreshView() {
        tableModel.setRowCount(0);

        List<Risk> openRisks = register.viewOpenRisks();

        for (Risk r : openRisks) {
            Object[] row = {
                    r.getId(),
                    r.getTitle(),
                    r.getCategory(),
                    r.getLikelihood(),
                    r.getImpact(),
                    r.getLikelihood() * r.getImpact(),
                    "Open"
            };
            tableModel.addRow(row);
        }

        matrixPanel.setRisks(openRisks);
        matrixPanel.repaint();
    }

    // MODIFIES: this
    // EFFECTS: if a row is selected in the risk table, copies that risk's
    //          displayed values into the form fields; otherwise does nothing
    private void loadSelectedRiskIntoForm() {
        int row = riskTable.getSelectedRow();
        if (row < 0) {
            return;
        }

        idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        titleField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        categoryField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        likelihoodSpinner.setValue((Integer) tableModel.getValueAt(row, 3));
        impactSpinner.setValue((Integer) tableModel.getValueAt(row, 4));
    }

    // MODIFIES: this
    // EFFECTS: clears the current table selection and resets all form
    //          fields to their default values
    private void clearForm() {
        riskTable.clearSelection();
        idField.setText("");
        titleField.setText("");
        categoryField.setText("");
        likelihoodSpinner.setValue(1);
        impactSpinner.setValue(1);
    }

    // EFFECTS: returns the currently displayed risk id from the form as an
    //          Integer, or returns null if the id field is blank or invalid
    private Integer getSelectedRiskIdFromForm() {
        String text = idField.getText().trim();
        if (text.isEmpty()) {
            return null;
        }

        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // MODIFIES: this
    // EFFECTS: if the given risk id appears in the table, selects that row
    //          and scrolls it into view; otherwise does nothing
    private void selectRiskInTable(int riskId) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            int id = (Integer) tableModel.getValueAt(i, 0);
            if (id == riskId) {
                riskTable.setRowSelectionInterval(i, i);
                riskTable.scrollRectToVisible(riskTable.getCellRect(i, 0, true));
                return;
            }
        }
    }

    // MODIFIES: this
    // EFFECTS: updates the status label text to the given message
    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    // EFFECTS: displays an error dialog containing the given message
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // EFFECTS: starts the GUI application on the Swing event dispatch thread
    public static void main(String[] args) {
        SwingUtilities.invokeLater(RiskAppGui::new);
    }

    @ExcludeFromJacocoGeneratedReport
    private static class RiskMatrixPanel extends JPanel {

        private List<Risk> risks = new ArrayList<>();

        // MODIFIES: this
        // EFFECTS: replaces the currently displayed risk list with a copy
        //          of the given list
        public void setRisks(List<Risk> risks) {
            this.risks = new ArrayList<>(risks);
        }

        // EFFECTS: draws a 5 by 5 visual risk matrix and displays the count
        //          of open risks in each likelihood and impact cell
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();



            int leftMargin = 50;
            int bottomMargin = 35;
            int topMargin = 20;
            int rightMargin = 20;

            int gridWidth = getWidth() - leftMargin - rightMargin;
            int gridHeight = getHeight() - topMargin - bottomMargin;
            int cellW = gridWidth / 5;
            int cellH = gridHeight / 5;

            int[][] counts = createCounts();
            drawMatrix(g2, counts, leftMargin, topMargin, cellW, cellH);
            drawAxes(g2, leftMargin, topMargin, gridWidth, gridHeight, cellW, cellH);

            g2.dispose();
        }

        // EFFECTS: returns a 5 by 5 array containing the number of risks
        //          in each likelihood and impact cell
        private int[][] createCounts() {
            int[][] counts = new int[5][5];

            for (Risk r : risks) {
                int likelihood = r.getLikelihood();
                int impact = r.getImpact();

                if (likelihood >= 1 && likelihood <= 5 && impact >= 1 && impact <= 5) {
                    counts[impact - 1][likelihood - 1]++;
                }
            }

            return counts;
        }

        // MODIFIES: g2
        // EFFECTS: draws all cells of the risk matrix
        private void drawMatrix(Graphics2D g2, int[][] counts, int leftMargin,
                                int topMargin, int cellW, int cellH) {
            for (int row = 0; row < 5; row++) {
                for (int col = 0; col < 5; col++) {
                    drawCell(g2, counts, row, col, leftMargin, topMargin, cellW, cellH);
                }
            }
        }

        // MODIFIES: g2
        // EFFECTS: draws one matrix cell and its displayed risk count
        private void drawCell(Graphics2D g2, int[][] counts, int row, int col,
                            int leftMargin, int topMargin, int cellW, int cellH) {
            int x = leftMargin + col * cellW;
            int y = topMargin + (4 - row) * cellH;
            int score = (col + 1) * (row + 1);

            g2.setColor(getCellColor(score));
            g2.fillRect(x, y, cellW, cellH);
            g2.setColor(Color.DARK_GRAY);
            g2.drawRect(x, y, cellW, cellH);

            drawCellCount(g2, counts[row][col], x, y, cellW, cellH);
        }

        // EFFECTS: returns the fill color for a cell with the given risk score
        private Color getCellColor(int score) {
            if (score <= 4) {
                return new Color(198, 239, 206);
            } else if (score <= 12) {
                return new Color(255, 235, 156);
            } else {
                return new Color(244, 204, 204);
            }
        }

        // MODIFIES: g2
        // EFFECTS: draws the count text centered in the given cell
        private void drawCellCount(Graphics2D g2, int count, int x, int y,
                                int cellW, int cellH) {
            String text = String.valueOf(count);
            FontMetrics fm = g2.getFontMetrics();
            int tx = x + (cellW - fm.stringWidth(text)) / 2;
            int ty = y + (cellH + fm.getAscent()) / 2 - 4;
            g2.drawString(text, tx, ty);
        }

        // MODIFIES: g2
        // EFFECTS: draws the axis titles and numeric labels
        private void drawAxes(Graphics2D g2, int leftMargin, int topMargin,
                            int gridWidth, int gridHeight, int cellW, int cellH) {
            g2.setColor(Color.BLACK);
            g2.drawString("Impact", 8, topMargin + gridHeight / 2);
            drawLikelihoodLabels(g2, leftMargin, topMargin, gridWidth, gridHeight, cellW);
            drawImpactLabels(g2, topMargin, cellH);
            g2.drawString("Likelihood", leftMargin + gridWidth / 2 - 25, topMargin + gridHeight + 32);
        }

        // MODIFIES: g2
        // EFFECTS: draws the likelihood numbers along the bottom axis
        private void drawLikelihoodLabels(Graphics2D g2, int leftMargin, int topMargin,
                                        int gridWidth, int gridHeight, int cellW) {
            for (int i = 0; i < 5; i++) {
                int labelX = leftMargin + i * cellW + cellW / 2;
                g2.drawString(String.valueOf(i + 1), labelX - 3, topMargin + gridHeight + 18);
            }
        }

        // MODIFIES: g2
        // EFFECTS: draws the impact numbers along the left axis
        private void drawImpactLabels(Graphics2D g2, int topMargin, int cellH) {
            for (int i = 0; i < 5; i++) {
                int labelY = topMargin + (4 - i) * cellH + cellH / 2;
                g2.drawString(String.valueOf(i + 1), 28, labelY + 4);
            }

            
        }
    }
}