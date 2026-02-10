// File: Mahasiswa.java
public class Mahasiswa {
    // Encapsulation: Variabel dibuat private
    private int id;
    private String nim;
    private String nama;
    private String jurusan;

    // Constructor
    public Mahasiswa(int id, String nim, String nama, String jurusan) {
        this.id = id;
        this.nim = nim;
        this.nama = nama;
        this.jurusan = jurusan;
    }

    // Getter dan Setter (Akses data)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getJurusan() { return jurusan; }
    public void setJurusan(String jurusan) { this.jurusan = jurusan; }
}