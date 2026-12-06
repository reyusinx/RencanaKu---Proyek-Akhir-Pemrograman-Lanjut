public class EnergiLog {
    private final int jam;
    private final Energi level;

    public EnergiLog(int jam, Energi level){
        this.jam = jam;
        this.level = level;
    }

    public int getJam(){
        return jam;
    }
    public Energi getLevel(){
        return level;
    }
}
