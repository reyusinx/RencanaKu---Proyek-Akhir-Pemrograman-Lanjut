public class DataTidakValidException extends Exception {
    public DataTidakValidException(String pesan) { super(pesan); }
}

// file ini fungsi untuk melempar saat data tidak valid: durasi <= 0, deadline negatif, ID duplikat/tidak ditemukan, dll.