package id.najlah.mentaritask;

public class TugasItem {
    private int id;
    private String judul;
    private String mataKuliah;
    private long deadlineMillis;
    private boolean selesai;

    public TugasItem(int id, String judul, String mataKuliah, long deadlineMillis, boolean selesai) {
        this.id = id;
        this.judul = judul;
        this.mataKuliah = mataKuliah;
        this.deadlineMillis = deadlineMillis;
        this.selesai = selesai;
    }

    public int getId() { return id; }
    public String getJudul() { return judul; }
    public String getMataKuliah() { return mataKuliah; }
    public long getDeadlineMillis() { return deadlineMillis; }
    public boolean isSelesai() { return selesai; }
    public void setSelesai(boolean selesai) { this.selesai = selesai; }
}
