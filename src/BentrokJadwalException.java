public class BentrokJadwalException extends Exception {
    public BentrokJadwalException(String pesan) { super(pesan); }
}

// ini fungsinya untuk melempar saat dua jadwal tetap tumpang tindih jamnya.