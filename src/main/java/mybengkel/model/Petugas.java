package mybengkel.model;

/** Petugas bengkel yang login dan mencatat servis (association dengan Servis). */
public class Petugas {

    private int id;
    private String username;
    private String password;   // hash SHA-256 (hex), bukan teks asli
    private String nama;

    public Petugas() {
    }

    public Petugas(int id, String username, String password, String nama) {
        this.id = id;
        setUsername(username);
        this.password = password;
        setNama(nama);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username tidak boleh kosong.");
        }
        this.username = username.trim();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
        }
        this.password = password;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama petugas tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    @Override
    public String toString() {
        return nama;
    }
}
