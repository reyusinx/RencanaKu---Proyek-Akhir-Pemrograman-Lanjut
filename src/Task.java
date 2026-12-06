import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Tugas dengan durasi, deadline, dependensi, dan kebutuhan energi. */
public class Task extends Activity implements Validatable {
    private final int durasiSlot;
    private final LocalDate deadline;
    private final List<String> dependensi;
    private final Energi kebutuhanEnergi;
    private boolean selesai;

    public Task(String id, String judul, int durasiSlot, LocalDate deadline,
                List<String> dependensi, Energi kebutuhanEnergi) {
        super(id, judul);
        this.durasiSlot = durasiSlot;
        this.deadline = deadline;
        this.dependensi = new ArrayList<>(dependensi);
        this.kebutuhanEnergi = kebutuhanEnergi;
    }

    public int getDurasiSlot() { return durasiSlot; }
    public LocalDate getDeadline() { return deadline; }
    public List<String> getDependensi() { return List.copyOf(dependensi); }
    public Energi getKebutuhanEnergi() { return kebutuhanEnergi; }
    public boolean isSelesai() { return selesai; }
    public void tandaiSelesai() { this.selesai = true; }

    public long sisaHari(LocalDate hariIni) { return ChronoUnit.DAYS.between(hariIni, deadline); }

    @Override
    public void validate() throws DataTidakValidException {
        if (getId() == null || !getId().matches("T\\d{3}"))
            throw new DataTidakValidException("ID tugas harus berformat T + 3 angka, mis. T001.");
        if (getJudul() == null || getJudul().isBlank())
            throw new DataTidakValidException("Judul tugas tidak boleh kosong.");
        if (durasiSlot <= 0)
            throw new DataTidakValidException("Durasi harus lebih dari 0 slot.");
        if (kebutuhanEnergi == null)
            throw new DataTidakValidException("Kebutuhan energi wajib diisi.");
        if (dependensi.contains(getId()))
            throw new DataTidakValidException("Tugas tidak boleh bergantung pada dirinya sendiri.");
    }

    @Override
    public String getDeskripsi() {
        return String.format("[TUGAS] %s %s | %d slot | deadline %s | energi %s | dep %s | %s",
                getId(), getJudul(), durasiSlot, deadline, kebutuhanEnergi.keProlog(),
                dependensi.isEmpty() ? "-" : dependensi, selesai ? "SELESAI" : "belum");
    }
}