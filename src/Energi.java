public enum Energi {
    RENDAH, SEDANG, TINGGI;

    public String keProlog() {
        return name().toLowerCase();
    }

    public static Energi dari(String teks) throws DataTidakValidException {
        if (teks != null) {
            for (Energi e : values()) {
                if (e.name().equalsIgnoreCase(teks.trim())) return e;
            }
        }
        throw new DataTidakValidException(
            "Level energi tidak dikenal: '" + teks + "' (pilih rendah/sedang/tinggi).");
    }
}