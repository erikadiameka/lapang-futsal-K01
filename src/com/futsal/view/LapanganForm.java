package com.futsal.view;

import com.futsal.util.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;

public class LapanganForm extends JDialog {
    private JTextField txtId;
    private JTextField txtNama;
    private JComboBox<String> cbJenisRumput;
    private JTable tblLapangan;
    private DefaultTableModel tableModel;

    private static final Color BG_MAIN        = new Color(244, 245, 249);
    private static final Color CARD_BG        = Color.WHITE;
    private static final Color BORDER_SUBTLE  = new Color(226, 229, 241);
    private static final Color TEXT_PRIMARY   = new Color(30, 34, 53);
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private static final Color ACCENT_PRIMARY = new Color(59, 91, 219);
    private static final Color ACCENT_HOVER   = new Color(47, 75, 191);

    public LapanganForm(Frame parent) {
        super(parent, "Data Master - Lapangan", true);
        setSize(760, 520);
        setLocationRelativeTo(parent);
        initUI();
        loadData();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(BG_MAIN);
        root.setBorder(new EmptyBorder(22, 24, 22, 24));

        // Header
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Data Lapangan");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Kelola daftar lapangan futsal dan jenis permukaan rumput.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_SECONDARY);

        header.add(title);
        header.add(Box.createRigidArea(new Dimension(0, 2)));
        header.add(subtitle);

        // Card Form
        JPanel formCard = new JPanel(new BorderLayout(0, 14));
        formCard.setBackground(CARD_BG);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 13);
        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setBackground(new Color(244, 245, 249));
        txtId.setFont(fieldFont);

        txtNama = new JTextField();
        txtNama.setFont(fieldFont);

        cbJenisRumput = new JComboBox<>(new String[]{"Sintetis", "Vinyl", "Matras"});
        cbJenisRumput.setFont(fieldFont);
        cbJenisRumput.setBackground(Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        fieldsPanel.add(createLabel("ID Lapangan"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        fieldsPanel.add(txtId, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        fieldsPanel.add(createLabel("Nama Lapangan"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        fieldsPanel.add(txtNama, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        fieldsPanel.add(createLabel("Jenis Rumput"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        fieldsPanel.add(cbJenisRumput, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);

        JButton btnReset  = createOutlineButton("Reset");
        JButton btnHapus  = createOutlineButton("Hapus");
        JButton btnUpdate = createOutlineButton("Update");
        JButton btnSimpan = createPrimaryButton("Simpan");

        btnPanel.add(btnReset);
        btnPanel.add(btnHapus);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnSimpan);

        formCard.add(fieldsPanel, BorderLayout.CENTER);
        formCard.add(btnPanel, BorderLayout.SOUTH);

        JPanel topWrapper = new JPanel(new BorderLayout(0, 14));
        topWrapper.setOpaque(false);
        topWrapper.add(header, BorderLayout.NORTH);
        topWrapper.add(formCard, BorderLayout.CENTER);

        // Tabel
        String[] cols = {"ID", "Nama Lapangan", "Jenis Rumput"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblLapangan = new JTable(tableModel);
        styleTable(tblLapangan);

        JScrollPane scrollPane = new JScrollPane(tblLapangan);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        root.add(topWrapper, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        setContentPane(root);

        tblLapangan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblLapangan.getSelectedRow() != -1) {
                int row = tblLapangan.getSelectedRow();
                txtId.setText(tableModel.getValueAt(row, 0).toString());
                txtNama.setText(tableModel.getValueAt(row, 1).toString());
                cbJenisRumput.setSelectedItem(tableModel.getValueAt(row, 2).toString());
            }
        });

        btnSimpan.addActionListener(e -> simpan());
        btnUpdate.addActionListener(e -> update());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> resetForm());
    }

    private void loadData() {
        tableModel.setRowCount(0);
        String sql = "SELECT id_lapangan, nama_lapangan, jenis_rumput FROM lapangan ORDER BY id_lapangan ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id_lapangan"),
                        rs.getString("nama_lapangan"),
                        rs.getString("jenis_rumput")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data lapangan: " + e.getMessage());
        }
    }

    private void simpan() {
        String nama = txtNama.getText().trim();
        String jenis = (String) cbJenisRumput.getSelectedItem();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama lapangan wajib diisi.");
            return;
        }
        String sql = "INSERT INTO lapangan (nama_lapangan, jenis_rumput) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, jenis);
            ps.executeUpdate();
            resetForm();
            loadData();
            JOptionPane.showMessageDialog(this, "Data lapangan berhasil disimpan.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void update() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data lapangan pada tabel terlebih dahulu.");
            return;
        }
        String sql = "UPDATE lapangan SET nama_lapangan = ?, jenis_rumput = ? WHERE id_lapangan = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtNama.getText().trim());
            ps.setString(2, (String) cbJenisRumput.getSelectedItem());
            ps.setInt(3, Integer.parseInt(txtId.getText().trim()));
            ps.executeUpdate();
            resetForm();
            loadData();
            JOptionPane.showMessageDialog(this, "Data lapangan berhasil diperbarui.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memperbarui: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapus() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data lapangan pada tabel terlebih dahulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus data lapangan ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM lapangan WHERE id_lapangan = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtId.getText().trim()));
            ps.executeUpdate();
            resetForm();
            loadData();
            JOptionPane.showMessageDialog(this, "Data lapangan berhasil dihapus.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        txtId.setText("");
        txtNama.setText("");
        cbJenisRumput.setSelectedIndex(0);
        tblLapangan.clearSelection();
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_PRIMARY);
        lbl.setPreferredSize(new Dimension(120, 26));
        return lbl;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(ACCENT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setPreferredSize(new Dimension(96, 34));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(ACCENT_HOVER); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(ACCENT_PRIMARY); }
        });
        return btn;
    }

    private JButton createOutlineButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createLineBorder(new Color(214, 220, 236), 1));
        btn.setPreferredSize(new Dimension(84, 34));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(241, 245, 255)); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(Color.WHITE); }
        });
        return btn;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_SUBTLE);
        table.setSelectionBackground(new Color(238, 242, 255));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setForeground(TEXT_SECONDARY);
        table.getTableHeader().setBackground(new Color(248, 249, 252));
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
    }
}
