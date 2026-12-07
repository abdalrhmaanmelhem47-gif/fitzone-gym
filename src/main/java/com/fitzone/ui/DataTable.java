package com.fitzone.ui;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.function.Supplier;

/** Read-only table that reloads its rows from a supplier. */
public class DataTable extends JPanel {

    private final DefaultTableModel model;
    private final Supplier<List<Object[]>> rows;

    public DataTable(String title, String[] columns, Supplier<List<Object[]>> rows) {
        super(new BorderLayout());
        this.rows = rows;
        this.model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(400, 200));
        setBorder(BorderFactory.createTitledBorder(title));
        add(scroll, BorderLayout.CENTER);
        refresh();
    }

    public final void refresh() {
        model.setRowCount(0);
        rows.get().forEach(model::addRow);
    }
}
