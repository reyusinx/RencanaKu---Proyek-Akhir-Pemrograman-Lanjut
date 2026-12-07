import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * Uji Java tanpa library eksternal.
 * Jalankan (dari folder RencanaKu/):
 *   javac -d out src/*.java test/RencanakuTests.java
 *   java -cp out RencanakuTests
 * Exit code 1 jika ada yang gagal.
 */
public class RencanakuTests {
    static int lulus = 0, gagal = 0;
    static final LocalDate HARI = LocalDate.of(2026, 11, 23);

    interface Uji { void jalan() throws Exception; }

    static void uji(String nama, Uji u) {
        try {
            u.jalan();
            lulus++;
            System.out.println("PASS  " + nama);
        } catch (Throwable t) {
            gagal++;
            System.out.println("FAIL  " + nama + " -> " + t);
        }
    }

    static void cek(boolean kondisi, String pesan) {
        if (!kondisi) throw new AssertionError(pesan);
    }

    static <E extends Exception> void harusLempar(Class<E> tipe, Uji u) throws Exception {
        try {
            u.jalan();
        } catch (Exception e) {
            if (tipe.isInstance(e)) return;
            throw new AssertionError("Exception salah: " + e);
        }
        throw new AssertionError("Seharusnya melempar " + tipe.getSimpleName());
    }

    public static void main(String[] args) {
        uji("T1 positif: Task valid tersimpan di Map dan List", () -> {
            Planner p = new Planner(HARI);
            p.tambahTask("T001", "Laporan", 2, 1, List.of(), Energi.SEDANG);
            cek(p.getTugas().containsKey("T001"), "tidak ada di Map");
            cek(p.getAktivitas().size() == 1, "tidak ada di List");
        });

        uji("T2 negatif: durasi 0 -> DataTidakValidException", () -> {
            Planner p = new Planner(HARI);
            harusLempar(DataTidakValidException.class,
                () -> p.tambahTask("T001", "X", 0, 1, List.of(), Energi.RENDAH));
        });

        uji("T3 negatif: deadline negatif -> DataTidakValidException", () -> {
            Planner p = new Planner(HARI);
            harusLempar(DataTidakValidException.class,
                () -> p.tambahTask("T001", "X", 1, -1, List.of(), Energi.RENDAH));
        });

        uji("T4 negatif: ID duplikat ditolak", () -> {
            Planner p = new Planner(HARI);
            p.tambahTask("T001", "A", 1, 1, List.of(), Energi.RENDAH);
            harusLempar(DataTidakValidException.class,
                () -> p.tambahTask("T001", "B", 1, 1, List.of(), Energi.RENDAH));
        });

        uji("T5 negatif: dependensi tidak ditemukan ditolak", () -> {
            Planner p = new Planner(HARI);
            harusLempar(DataTidakValidException.class,
                () -> p.tambahTask("T002", "B", 1, 1, List.of("T999"), Energi.RENDAH));
        });

        uji("T6 negatif: jadwal 09-11 lalu 10-12 -> BentrokJadwalException", () -> {
            Planner p = new Planner(HARI);
            p.tambahJadwal("K01", "A", 9, 11);
            harusLempar(BentrokJadwalException.class,
                () -> p.tambahJadwal("K02", "B", 10, 12));
        });

        uji("T7 batas: jadwal 09-10 lalu 10-11 TIDAK bentrok", () -> {
            Planner p = new Planner(HARI);
            p.tambahJadwal("K01", "A", 9, 10);
            p.tambahJadwal("K02", "B", 10, 11);
            cek(p.getAktivitas().size() == 2, "jadwal kedua tidak tersimpan");
        });

        uji("T8 prioritas: deadline sama -> durasi lebih pendek dulu; selesai disaring", () -> {
            Planner p = new Planner(HARI);
            p.tambahTask("T001", "Panjang", 3, 1, List.of(), Energi.RENDAH);
            p.tambahTask("T002", "Pendek", 1, 1, List.of(), Energi.RENDAH);
            p.tambahTask("T003", "Mendesak", 1, 0, List.of(), Energi.RENDAH);
            p.tambahTask("T004", "Selesai", 1, 0, List.of(), Energi.RENDAH);
            p.tandaiSelesai("T004");
            List<String> id = p.urutkanPrioritas().stream().map(Task::getId).toList();
            cek(id.equals(List.of("T003", "T002", "T001")), "urutan salah: " + id);
        });

        uji("T9 slot kosong: jadwal 13-15 menghilangkan jam13 dan jam14", () -> {
            Planner p = new Planner(HARI);
            p.tambahJadwal("K01", "Kuliah", 13, 15);
            List<Integer> s = p.hitungSlotKosong();
            cek(!s.contains(13) && !s.contains(14) && s.contains(15) && s.contains(12),
                "slot salah: " + s);
        });

        uji("T10 ID Java T001 diekspor sebagai t001 + dependensi + selesai", () -> {
            Planner p = new Planner(HARI);
            p.muatDataContoh();
            String f = p.buatFakta();
            cek(f.contains("tugas(t001).")
                && f.contains("bergantung(t002, t001).")
                && f.contains("selesai(t001).")
                && f.contains("energi_user(jam09, tinggi).")
                && f.contains("deadline(t002, 2).")
                && !f.contains("slot_kosong(jam13)."),
                "isi fakta salah");
        });

        uji("T11 eksporFakta menulis file", () -> {
            Planner p = new Planner(HARI);
            p.muatDataContoh();
            Path tmp = Files.createTempFile("fakta", ".pl");
            p.eksporFakta(tmp);
            cek(Files.readString(tmp).contains("tugas(t004)."), "file kosong/salah");
        });

        uji("T12 negatif: level energi tidak dikenal", () ->
            harusLempar(DataTidakValidException.class, () -> Energi.dari("super")));

        uji("T13 negatif: tandai selesai ID tidak ada", () -> {
            Planner p = new Planner(HARI);
            harusLempar(DataTidakValidException.class, () -> p.tandaiSelesai("T404"));
        });

        System.out.printf("%nLulus: %d, Gagal: %d%n", lulus, gagal);
        if (gagal > 0) System.exit(1);
    }
}