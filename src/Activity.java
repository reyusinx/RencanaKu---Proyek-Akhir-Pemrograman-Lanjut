public abstract class Activity {
    private final String id;
    private final String judul;

    protected Activity(String id, String judul) {
        this.id = id;
        this.judul = judul;
    }

    public String getId() {
        return id;
    }
    
    public String getJudul(){
        return judul;
    }

    public abstract String getDeskripsi();
}
