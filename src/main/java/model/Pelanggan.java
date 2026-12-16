package model;

public class Pelanggan {
    private String id;
    private String nik;
    private String nama;
    private String telepon;
    private String noSim;
    private boolean terverifikasi;

    public Pelanggan(String id, String nik, String nama, String telepon, String noSim, boolean terverifikasi) {
        this.id = id;
        setNik(nik);
        setNama(nama);
        setTelepon(telepon);
        setNoSim(noSim);
        this.terverifikasi = terverifikasi;
    }

    public String getId() { return id; }
    public String getNik() { return nik; }
    public String getNama() { return nama; }
    public String getTelepon() { return telepon; }
    public String getNoSim() { return noSim; }
    public boolean isTerverifikasi() { return terverifikasi; }
    public String getStatusText() { return terverifikasi ? "Terverifikasi" : "Belum Verifikasi"; }

    public void setNik(String nik) {
        if (nik == null || !nik.matches("\\d{16}"))
            throw new IllegalArgumentException("NIK harus 16 digit angka.");
        this.nik = nik;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty())
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        this.nama = nama.trim();
    }

    public void setTelepon(String telepon) {
        if (telepon == null || !telepon.matches("^(08|\\+628)\\d{8,11}$"))
            throw new IllegalArgumentException("No. HP harus diawali 08 atau +628.");
        this.telepon = telepon;
    }

    public void setNoSim(String noSim) {
        if (noSim == null || !noSim.matches("\\d{12,14}"))
            throw new IllegalArgumentException("No. SIM harus 12-14 digit angka.");
        this.noSim = noSim;
    }

    public void setTerverifikasi(boolean terverifikasi) {
        this.terverifikasi = terverifikasi;
    }

    @Override
    public String toString() {
        return id + " - " + nama;
    }
}
