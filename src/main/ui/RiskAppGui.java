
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
import java.awt.*;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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

    private void initializeFrame() {
        setTitle("Risk Register");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");

        JMenuItem loadItem = new JMenuItem("Load");
        loadItem.addActionListener(e -> loadRiskRegister());

        JMenuItem saveItem = new JMenuItem("Save");
        saveItem.addActionListener(e -> saveRiskRegister());

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> dispose());

        fileMenu.add(loadItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    private void buildContent() {
        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);
    }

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

    private JPanel buildFormAndButtonsPanel() {
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBorder(new EmptyBorder(0, 10, 0, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Risk Details"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        idField = new JTextField();
        idField.setEditable(false);

        titleField = new JTextField();
        categoryField = new JTextField();

        likelihoodSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));
        impactSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("ID:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        formPanel.add(idField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Title:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        formPanel.add(titleField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Category:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        formPanel.add(categoryField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("Likelihood:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        formPanel.add(likelihoodSpinner, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("Impact:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        formPanel.add(impactSpinner, gbc);

        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Actions"));

        JButton addButton = new JButton("Add Risk");
        JButton updateButton = new JButton("Update Risk");
        JButton closeButton = new JButton("Close Risk");
        JButton removeButton = new JButton("Remove Risk");
        JButton clearButton = new JButton("Clear Form");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> addRisk());
        updateButton.addActionListener(e -> updateRisk());
        closeButton.addActionListener(e -> closeRisk());
        removeButton.addActionListener(e -> removeRisk());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> refreshView());

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(closeButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);

        rightPanel.add(formPanel, BorderLayout.NORTH);
        rightPanel.add(buttonPanel, BorderLayout.CENTER);

        return rightPanel;
    }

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

    private void refreshView() {
        tableModel.setRowCount(0);

        List<Risk> openRisks = register.getOpenRisks();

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

    private void clearForm() {
        riskTable.clearSelection();
        idField.setText("");
        titleField.setText("");
        categoryField.setText("");
        likelihoodSpinner.setValue(1);
        impactSpinner.setValue(1);
    }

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

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RiskAppGui::new);
    }

    
    private static class RiskMatrixPanel extends JPanel {

        private List<Risk> risks = new ArrayList<>();

        public void setRisks(List<Risk> risks) {
            this.risks = new ArrayList<>(risks);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            int width = getWidth();
            int height = getHeight();

            int leftMargin = 50;
            int bottomMargin = 35;
            int topMargin = 20;
            int rightMargin = 20;

            int gridWidth = width - leftMargin - rightMargin;
            int gridHeight = height - topMargin - bottomMargin;

            int cellW = gridWidth / 5;
            int cellH = gridHeight / 5;

            int[][] counts = new int[5][5];

            for (Risk r : risks) {
                int likelihood = r.getLikelihood();
                int impact = r.getImpact();

                if (likelihood >= 1 && likelihood <= 5 && impact >= 1 && impact <= 5) {
                    counts[impact - 1][likelihood - 1]++;
                }
            }

            for (int row = 0; row < 5; row++) {
                for (int col = 0; col < 5; col++) {
                    int x = leftMargin + col * cellW;
                    int y = topMargin + (4 - row) * cellH;

                    int score = (col + 1) * (row + 1);

                    if (score <= 4) {
                        g2.setColor(new Color(198, 239, 206));
                    } else if (score <= 12) {
                        g2.setColor(new Color(255, 235, 156));
                    } else {
                        g2.setColor(new Color(244, 204, 204));
                    }

                    g2.fillRect(x, y, cellW, cellH);
                    g2.setColor(Color.DARK_GRAY);
                    g2.drawRect(x, y, cellW, cellH);

                    int count = counts[row][col];
                    String text = String.valueOf(count);
                    FontMetrics fm = g2.getFontMetrics();
                    int tx = x + (cellW - fm.stringWidth(text)) / 2;
                    int ty = y + (cellH + fm.getAscent()) / 2 - 4;
                    g2.drawString(text, tx, ty);
                }
            }

            g2.setColor(Color.BLACK);
            g2.drawString("Impact", 8, topMargin + gridHeight / 2);

            for (int i = 0; i < 5; i++) {
                int labelX = leftMargin + i * cellW + cellW / 2;
                g2.drawString(String.valueOf(i + 1), labelX - 3, topMargin + gridHeight + 18);
            }

            for (int i = 0; i < 5; i++) {
                int labelY = topMargin + (4 - i) * cellH + cellH / 2;
                g2.drawString(String.valueOf(i + 1), 28, labelY + 4);
            }

            g2.drawString("Likelihood", leftMargin + gridWidth / 2 - 25, topMargin + gridHeight + 32);

            g2.dispose();
        }
    }
}