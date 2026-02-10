import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class AplikasiMahasiswa extends JFrame {

    // --- WARNA ---
    private final Color WARNA_UTAMA = new Color(248, 187, 208);
    private final Color WARNA_BG = new Color(255, 250, 252);
    private final Color WARNA_TEKS = new Color(60, 60, 60);

    // Komponen GUI
    private JTextField txtNIM, txtNama, txtJurusan;
    private JButton btnSimpan, btnEdit, btnHapus, btnClear;
    private JTable tabelMahasiswa;
    private DefaultTableModel model;

    private String idBaris = "";

    public AplikasiMahasiswa() {
        // --- SETUP WINDOW ---
        setTitle("Aplikasi Mahasiswa");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // 1. HEADER
        JPanel panelHeader = new JPanel(new GridBagLayout());
        panelHeader.setBackground(WARNA_UTAMA);
        panelHeader.setPreferredSize(new Dimension(1000, 80));

        JLabel lblJudul = new JLabel("DATA MAHASISWA");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblJudul.setForeground(Color.WHITE);
        lblJudul.setUI(new javax.swing.plaf.basic.BasicLabelUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                ((Graphics2D)g).setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setColor(new Color(0,0,0,40));
                g.drawString("DATA MAHASISWA", 2, 28);
                super.paint(g, c);
            }
        });
        panelHeader.add(lblJudul);
        add(panelHeader, BorderLayout.NORTH);

        // 2. FORM INPUT
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(WARNA_BG);
        panelForm.setPreferredSize(new Dimension(320, 0));
        panelForm.setBorder(new EmptyBorder(20, 25, 20, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 5, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        Font fontLabel = new Font("SansSerif", Font.BOLD, 14);
        Font fontInput = new Font("SansSerif", Font.PLAIN, 14);

        // Input NIM
        JLabel lbl1 = new JLabel("NIM Mahasiswa");
        lbl1.setFont(fontLabel);
        lbl1.setForeground(WARNA_TEKS);
        panelForm.add(lbl1, gbc);
        gbc.gridy++;
        txtNIM = buatTextField();
        txtNIM.setFont(fontInput);
        panelForm.add(txtNIM, gbc);

        // Input Nama
        gbc.gridy++;
        JLabel lbl2 = new JLabel("Nama Lengkap");
        lbl2.setFont(fontLabel);
        lbl2.setForeground(WARNA_TEKS);
        panelForm.add(lbl2, gbc);
        gbc.gridy++;
        txtNama = buatTextField();
        txtNama.setFont(fontInput);
        panelForm.add(txtNama, gbc);

        // Input Jurusan
        gbc.gridy++;
        JLabel lbl3 = new JLabel("Jurusan");
        lbl3.setFont(fontLabel);
        lbl3.setForeground(WARNA_TEKS);
        panelForm.add(lbl3, gbc);
        gbc.gridy++;
        txtJurusan = buatTextField();
        txtJurusan.setFont(fontInput);
        panelForm.add(txtJurusan, gbc);

        // Tombol
        JPanel panelTombol = new JPanel(new GridLayout(4, 1, 10, 10));
        panelTombol.setOpaque(false);

        btnSimpan = buatTombol("SIMPAN", WARNA_UTAMA);
        btnEdit   = buatTombol("UBAH / EDIT", WARNA_UTAMA);
        btnHapus  = buatTombol("HAPUS", WARNA_UTAMA);
        btnClear  = buatTombol("RESET", new Color(220, 220, 220));

        panelTombol.add(btnSimpan);
        panelTombol.add(btnEdit);
        panelTombol.add(btnHapus);
        panelTombol.add(btnClear);

        gbc.gridy++;
        gbc.insets = new Insets(30, 0, 0, 0);
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.NORTH;
        panelForm.add(panelTombol, gbc);
        add(panelForm, BorderLayout.WEST);

        // 3. TABEL
        setupTabel();
        JScrollPane scrollPane = new JScrollPane(tabelMahasiswa);
        scrollPane.setBorder(new EmptyBorder(20, 20, 20, 20));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);

        // Logika
        aksiTombol();
        loadData();
    }

    private JTextField buatTextField() {
        JTextField field = new JTextField(15);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(WARNA_UTAMA, 1, true),
                new EmptyBorder(6, 8, 6, 8)
        ));
        return field;
    }

    private JButton buatTombol(String teks, Color warnaBg) {
        JButton btn = new JButton(teks);
        btn.setBackground(warnaBg);
        if (warnaBg.equals(WARNA_UTAMA)) {
            btn.setForeground(WARNA_TEKS);
        } else {
            btn.setForeground(Color.BLACK);
        }
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(warnaBg.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(warnaBg);
            }
        });
        return btn;
    }

    private void setupTabel() {
        // KITA TAMBAHKAN KOLOM KE-5: "ID_ASLI" (Tapi nanti kita sembunyikan)
        String[] kolom = {"No", "NIM", "Nama Mahasiswa", "Jurusan", "ID_ASLI"};

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tabelMahasiswa = new JTable(model);

        // --- VISUAL TABEL ---
        tabelMahasiswa.setRowHeight(35);
        tabelMahasiswa.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tabelMahasiswa.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelMahasiswa.setShowVerticalLines(false);
        tabelMahasiswa.setGridColor(new Color(240, 240, 240));

        tabelMahasiswa.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        tabelMahasiswa.getTableHeader().setBackground(WARNA_UTAMA);
        tabelMahasiswa.getTableHeader().setForeground(WARNA_TEKS);
        tabelMahasiswa.getTableHeader().setOpaque(true);
        tabelMahasiswa.getTableHeader().setPreferredSize(new Dimension(0, 40));

        // Lebar Kolom
        tabelMahasiswa.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabelMahasiswa.getColumnModel().getColumn(0).setMaxWidth(60);
        tabelMahasiswa.getColumnModel().getColumn(1).setPreferredWidth(120);
        tabelMahasiswa.getColumnModel().getColumn(1).setMaxWidth(150);

        // --- TRIK: SEMBUNYIKAN KOLOM KE-5 (ID_ASLI) ---
        // Kolom indeks ke-4 (karena mulai dari 0) adalah ID_ASLI
        tabelMahasiswa.getColumnModel().getColumn(4).setMinWidth(0);
        tabelMahasiswa.getColumnModel().getColumn(4).setMaxWidth(0);
        tabelMahasiswa.getColumnModel().getColumn(4).setWidth(0);

        // Rata Tengah
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tabelMahasiswa.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tabelMahasiswa.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
    }

    // --- LOAD DATA DENGAN NOMOR URUT MANUAL ---
    private void loadData() {
        model.setRowCount(0);
        try {
            Connection conn = Koneksi.configDB();
            Statement stat = conn.createStatement();

            // Tetap urutkan berdasarkan ID agar data baru ada di bawah
            ResultSet res = stat.executeQuery("SELECT * FROM mahasiswa ORDER BY id ASC");

            int noUrut = 1; // Variabel untuk nomor urut visual (1, 2, 3...)

            while (res.next()) {
                model.addRow(new Object[]{
                        noUrut++,               // Kolom 0: Tampilkan Nomor Urut Java
                        res.getString("nim"),   // Kolom 1
                        res.getString("nama"),  // Kolom 2
                        res.getString("jurusan"),// Kolom 3
                        res.getString("id")     // Kolom 4: ID DATABASE (Disembunyikan)
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal Load: " + e.getMessage());
        }
    }

    private void aksiTombol() {
        tabelMahasiswa.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int baris = tabelMahasiswa.getSelectedRow();
                if (baris != -1) {
                    // Ambil data dari kolom yang benar
                    // Kolom 0 itu Nomor Urut (jangan diambil untuk ID)
                    // Kolom 4 itu ID Asli Database (Tersembunyi) -> Ambil ini untuk 'idBaris'

                    idBaris = tabelMahasiswa.getValueAt(baris, 4).toString();
                    txtNIM.setText(tabelMahasiswa.getValueAt(baris, 1).toString());
                    txtNama.setText(tabelMahasiswa.getValueAt(baris, 2).toString());
                    txtJurusan.setText(tabelMahasiswa.getValueAt(baris, 3).toString());
                }
            }
        });

        btnSimpan.addActionListener(e -> {
            if (txtNIM.getText().isEmpty()) return;
            try {
                Connection conn = Koneksi.configDB();
                PreparedStatement pst = conn.prepareStatement("INSERT INTO mahasiswa (nim, nama, jurusan) VALUES (?, ?, ?)");
                pst.setString(1, txtNIM.getText());
                pst.setString(2, txtNama.getText());
                pst.setString(3, txtJurusan.getText());
                pst.executeUpdate();
                loadData(); kosongkanForm();
                JOptionPane.showMessageDialog(this, "Berhasil Disimpan!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        btnEdit.addActionListener(e -> {
            if (idBaris.isEmpty()) return;
            try {
                Connection conn = Koneksi.configDB();
                // Query pakai id database
                PreparedStatement pst = conn.prepareStatement("UPDATE mahasiswa SET nim=?, nama=?, jurusan=? WHERE id=?");
                pst.setString(1, txtNIM.getText());
                pst.setString(2, txtNama.getText());
                pst.setString(3, txtJurusan.getText());
                pst.setString(4, idBaris); // idBaris diambil dari kolom tersembunyi
                pst.executeUpdate();
                loadData(); kosongkanForm();
                JOptionPane.showMessageDialog(this, "Berhasil Diedit!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        btnHapus.addActionListener(e -> {
            if (idBaris.isEmpty()) return;
            int ans = JOptionPane.showConfirmDialog(this, "Hapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (ans == JOptionPane.YES_OPTION) {
                try {
                    Connection conn = Koneksi.configDB();
                    PreparedStatement pst = conn.prepareStatement("DELETE FROM mahasiswa WHERE id=?");
                    pst.setString(1, idBaris);
                    pst.executeUpdate();
                    loadData(); kosongkanForm();
                    JOptionPane.showMessageDialog(this, "Berhasil Dihapus!");
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
            }
        });

        btnClear.addActionListener(e -> kosongkanForm());
    }

    private void kosongkanForm() {
        txtNIM.setText(""); txtNama.setText(""); txtJurusan.setText("");
        idBaris = ""; tabelMahasiswa.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AplikasiMahasiswa().setVisible(true));
    }
}