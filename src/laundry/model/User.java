package laundry.model;

public class User extends BaseEntity {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_PETUGAS = "PETUGAS";

    private String username;
    private String passwordHash;
    private String nama;
    private String role;

    public User() {
        this(0, "", null, "", ROLE_PETUGAS);
    }

    public User(int id, String username, String passwordHash, String nama, String role) {
        super(id);
        this.username = username;
        this.passwordHash = passwordHash;
        this.nama = nama;
        this.role = role;
    }

    public User salinTanpaPassword() {
        return new User(getId(), username, null, nama, role);
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return nama;
    }
}
