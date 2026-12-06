/** Jadwal tetap (kuliah/kerja). Menempati slot jamMulai .. jamSelesai-1. */
public class FixedSchedule extends Activity implements Validatable {
    public static final int JAM_MIN = 8;
    public static final int JAM_MAX = 21; // batas akhir (eksklusif untuk slot terakhir jam20)

    private final int jamMulai;
    private final int jamSelesai;

    public FixedSchedule(String id, String judul, int jamMulai, int jamSelesai) {
        super(id, judul);
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
    }

    public int getJamMulai() { return jamMulai; }
    public int getJamSelesai() { return jamSelesai; }

    /** 09-10 dan 10-11 TIDAK bentrok (batas bertemu). */
    public boolean bentrokDengan(FixedSchedule lain) {
        return jamMulai < lain.jamSelesai && lain.jamMulai < jamSelesai;
    }

    public boolean mencakupSlot(int jam) { return jam >= jamMulai && jam < jamSelesai; }

    @Override
    public void validate() throws DataTidakValidException {
        if (getId() == null || getId().isBlank())
            throw new DataTidakValidException("ID jadwal tidak boleh kosong.");
        if (getJudul() == null || getJudul().isBlank())
            throw new DataTidakValidException("Judul jadwal tidak boleh kosong.");
        if (jamMulai < JAM_MIN || jamSelesai > JAM_MAX || jamMulai >= jamSelesai)
            throw new DataTidakValidException("Jam jadwal harus di rentang " + JAM_MIN + "-" + JAM_MAX
                    + " dan jam mulai < jam selesai.");
    }

    @Override
    public String getDeskripsi() {
        return String.format("[JADWAL] %s %s | %02d:00-%02d:00", getId(), getJudul(), jamMulai, jamSelesai);
    }
}