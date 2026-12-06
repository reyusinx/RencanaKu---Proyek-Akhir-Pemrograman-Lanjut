import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Versi GUI dari RencanakuApp. Memakai Planner yang sama; tidak mengubah logika inti. */
public class RencanakuGUI {
    private final Planner planner = new Planner(LocalDate.now());
    private final JTextArea log = new JTextArea(18, 70);
    private final Path fileFakta = Path.of("prolog", "fakta.pl");

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new RencanakuGUI().tampilkan());
    }

    private void tampilkan() {
        JFrame f = new JFrame("Rencanaku");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLayout(new BorderLayout(8, 8));

        JPanel menu = new JPanel(new GridLayout(0, 2, 6, 6));
        menu.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        menu.add(tombol("Tambah Tugas",    this::dialogTambahTugas));
        menu.add(tombol("Tambah Jadwal",   this::dialogTambahJadwal));
        menu.add(tombol("Catat Energi",    this::dialogCatatEnergi));
        menu.add(tombol("Tandai Selesai",  this::dialogTandaiSelesai));
        menu.add(tombol("Lihat Prioritas", this::tampilPrioritas));
        menu.add(tombol("Lihat Slot Kosong", this::tampilSlotKosong));
        menu.add(tombol("Lihat Aktivitas", this::tampilAktivitas));
        menu.add(tombol("Muat Data Contoh", this::muatContoh));
        menu.add(tombol("Ekspor Fakta ke Prolog", this::eksporFakta));
        menu.add(tombol("Bersihkan Log", () -> log.setText("")));

        log.setEditable(false);
        log.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        f.add(menu, BorderLayout.NORTH);
        f.add(new JScrollPane(log), BorderLayout.CENTER);
        f.pack();
        f.setMinimumSize(new Dimension(720, 480));
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    private JButton tombol(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> {
            try { aksi.run(); }
            catch (RuntimeException ex) { cetak("ERROR: " + ex.getMessage()); }
        });
        return b;
    }

    private void cetak(String s) { log.append(s + "\n"); }

    // ---------- dialog: tambah tugas ----------
    private void dialogTambahTugas() {
        JTextField id = new JTextField(), judul = new JTextField();
        JTextField durasi = new JTextField(), sisa = new JTextField(), dep = new JTextField();
        JComboBox<Energi> energi = new JComboBox<>(Energi.values());

        JPanel p = grid(
            "ID (T001)", id, "Judul", judul,
            "Durasi (slot)", durasi, "Deadline (hari dari hari ini)", sisa,
            "Dependensi (pisah koma, kosongkan jika tidak ada)", dep,
            "Kebutuhan energi", energi);

        if (showDialog(p, "Tambah Tugas") != JOptionPane.OK_OPTION) return;
        try {
            List<String> deps = new ArrayList<>();
            for (String s : dep.getText().split(","))
                if (!s.isBlank()) deps.add(s.trim().toUpperCase());
            planner.tambahTask(id.getText().trim().toUpperCase(), judul.getText().trim(),
                Integer.parseInt(durasi.getText().trim()),
                Integer.parseInt(sisa.getText().trim()),
                deps, (Energi) energi.getSelectedItem());
            cetak("OK: tugas " + id.getText() + " ditambahkan");
        } catch (NumberFormatException e) {
            cetak("ERROR: durasi dan deadline harus angka bulat");
        } catch (Exception e) {
            cetak("ERROR: " + e.getMessage());
        }
    }

    // ---------- dialog: tambah jadwal ----------
    private void dialogTambahJadwal() {
        JTextField id = new JTextField(), judul = new JTextField();
        JTextField mulai = new JTextField(), selesai = new JTextField();
        JPanel p = grid(
            "ID jadwal (K01)", id, "Judul", judul,
            "Jam mulai (8-20)", mulai, "Jam selesai (9-21)", selesai);
        if (showDialog(p, "Tambah Jadwal Tetap") != JOptionPane.OK_OPTION) return;
        try {
            planner.tambahJadwal(id.getText().trim().toUpperCase(), judul.getText().trim(),
                Integer.parseInt(mulai.getText().trim()),
                Integer.parseInt(selesai.getText().trim()));
            cetak("OK: jadwal " + id.getText() + " ditambahkan");
        } catch (NumberFormatException e) {
            cetak("ERROR: jam harus angka");
        } catch (Exception e) {
            cetak("ERROR: " + e.getMessage());
        }
    }

    // ---------- dialog: catat energi ----------
    private void dialogCatatEnergi() {
        JTextField jam = new JTextField();
        JComboBox<Energi> level = new JComboBox<>(Energi.values());
        JPanel p = grid("Jam (8-20)", jam, "Level energi", level);
        if (showDialog(p, "Catat Energi") != JOptionPane.OK_OPTION) return;
        try {
            planner.catatEnergi(Integer.parseInt(jam.getText().trim()),
                                (Energi) level.getSelectedItem());
            cetak("OK: energi jam " + jam.getText() + " dicatat");
        } catch (NumberFormatException e) {
            cetak("ERROR: jam harus angka");
        } catch (Exception e) {
            cetak("ERROR: " + e.getMessage());
        }
    }

    // ---------- dialog: tandai selesai ----------
    private void dialogTandaiSelesai() {
        String id = JOptionPane.showInputDialog(null,
            "ID tugas yang selesai (mis. T001):", "Tandai Selesai",
            JOptionPane.QUESTION_MESSAGE);
        if (id == null || id.isBlank()) return;
        try {
            planner.tandaiSelesai(id.trim().toUpperCase());
            cetak("OK: " + id.trim().toUpperCase() + " ditandai selesai");
        } catch (Exception e) {
            cetak("ERROR: " + e.getMessage());
        }
    }

    // ---------- aksi tanpa dialog ----------
    private void tampilPrioritas() {
        List<Task> u = planner.urutkanPrioritas();
        if (u.isEmpty()) { cetak("Tidak ada tugas yang belum selesai."); return; }
        cetak("--- Prioritas (deadline terdekat, lalu durasi terpendek) ---");
        u.forEach(t -> cetak(t.getDeskripsi()));
    }

    private void tampilSlotKosong() {
        cetak("Slot kosong: " + planner.hitungSlotKosong().stream().map(Planner::slotProlog).toList());
    }

    private void tampilAktivitas() {
        cetak("--- Semua aktivitas ---");
        planner.getAktivitas().forEach(a -> cetak(a.getDeskripsi()));
    }

    private void muatContoh() {
        try {
            planner.muatDataContoh();
            cetak("OK: data contoh dimuat");
        } catch (Exception e) {
            cetak("ERROR: " + e.getMessage());
        }
    }

    private void eksporFakta() {
        try {
            planner.eksporFakta(fileFakta);
            cetak("OK: fakta ditulis ke " + fileFakta.toAbsolutePath());
        } catch (Exception e) {
            cetak("ERROR: " + e.getMessage());
        }
    }

    // ---------- util ----------
    private JPanel grid(Object... pasangan) {
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 4));
        for (int i = 0; i < pasangan.length; i += 2) {
            p.add(new JLabel((String) pasangan[i]));
            p.add(pasangan[i + 1] instanceof JComponent c ? c : new JLabel(String.valueOf(pasangan[i + 1])));
        }
        return p;
    }

    private int showDialog(JPanel isi, String judul) {
        return JOptionPane.showConfirmDialog(null, isi, judul,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    }
}