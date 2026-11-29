package com.bank;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileOutputStream;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

public class TransactionsFrame extends JFrame {

    private final Color BLUE = new Color(25, 65, 130);
    private final Color LIGHT = new Color(242, 246, 252);
    private final Color TEXT = new Color(45, 55, 72);

    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;

    private final Object[][] data = {
        {"11 Nov 2026", "Initial Deposit", "Credit", "Rs. 5,000"},
        {"10 Nov 2026", "ATM Withdrawal", "Debit", "Rs. 2,000"},
        {"09 Nov 2026", "Money Received", "Credit", "Rs. 3,000"},
        {"08 Nov 2026", "Fund Transfer", "Debit", "Rs. 1,500"},
        {"07 Nov 2026", "Cash Deposit", "Credit", "Rs. 4,000"}
    };

    public TransactionsFrame() {

        setTitle("SMART BANKING - Transactions");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(LIGHT);
        main.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel heading = new JLabel("Transaction History");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(TEXT);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(heading, BorderLayout.WEST);

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(250, 38));
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton searchButton = new JButton("Search");
        searchButton.setBackground(BLUE);
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setOpaque(false);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        top.add(searchPanel, BorderLayout.EAST);

        String[] columns = {
            "Date", "Description", "Type", "Amount"
        };

        model = new DefaultTableModel(data, columns);
        table = new JTable(model);

        table.setRowHeight(35);
        table.setFont(new Font("Arial", Font.PLAIN, 14));

        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14)
        );
        table.getTableHeader().setBackground(BLUE);
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        searchButton.addActionListener(e -> searchTransactions());
        searchField.addActionListener(e -> searchTransactions());

        JButton backButton = new JButton("Back to Dashboard");
        backButton.setBackground(BLUE);
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> dispose());

        JButton pdfButton = new JButton("Download PDF Statement");
        pdfButton.setBackground(new Color(25, 130, 90));
        pdfButton.setForeground(Color.WHITE);
        pdfButton.setFocusPainted(false);
        pdfButton.addActionListener(e -> downloadPDF());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        bottom.setOpaque(false);
        bottom.add(backButton);
        bottom.add(pdfButton);

        main.add(top, BorderLayout.NORTH);
        main.add(scroll, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        add(main);
    }

    private void searchTransactions() {

        String search = searchField.getText().trim().toLowerCase();

        model.setRowCount(0);

        for (Object[] row : data) {

            String description = row[1].toString().toLowerCase();
            String type = row[2].toString().toLowerCase();

            if (description.contains(search) || type.contains(search)) {
                model.addRow(row);
            }
        }
    }

    private void downloadPDF() {

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(
            new java.io.File("Bank_Statement.pdf")
        );

        int result = chooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            java.io.File file = chooser.getSelectedFile();

            if (!file.getName().toLowerCase().endsWith(".pdf")) {
                file = new java.io.File(file.getAbsolutePath() + ".pdf");
            }

            Document document = new Document();

            try {

                PdfWriter.getInstance(
                    document,
                    new FileOutputStream(file)
                );

                document.open();

                Paragraph title = new Paragraph("SMART BANKING");
                title.setAlignment(Paragraph.ALIGN_CENTER);
                document.add(title);

                document.add(new Paragraph("Bank Transaction Statement"));
                document.add(new Paragraph(" "));

                PdfPTable pdfTable = new PdfPTable(4);

                pdfTable.addCell("Date");
                pdfTable.addCell("Description");
                pdfTable.addCell("Type");
                pdfTable.addCell("Amount");

                for (int i = 0; i < model.getRowCount(); i++) {

                    for (int j = 0; j < model.getColumnCount(); j++) {

                        pdfTable.addCell(
                            model.getValueAt(i, j).toString()
                        );
                    }
                }

                document.add(pdfTable);
                document.close();

                JOptionPane.showMessageDialog(
                    this,
                    "PDF Statement Downloaded Successfully!"
                );

            } catch (Exception ex) {

                if (document.isOpen()) {
                    document.close();
                }

                JOptionPane.showMessageDialog(
                    this,
                    "Error generating PDF: " + ex.getMessage()
                );
            }
        }
    }
}