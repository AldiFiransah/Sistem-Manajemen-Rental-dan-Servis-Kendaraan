package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class TransaksiSewa {
    private String kode;
    private Pelanggan pelanggan;
    private String kendaraan;
    private LocalDate mulai;
    private LocalDate selesai;
    private double totalBiaya;

    public TransaksiSewa(String kode, Pelanggan pelanggan, Kendaraan kendaraan,
                         LocalDate mulai, LocalDate selesai, boolean pakaiSupir) {
        if (pelanggan == null || !pelanggan.isTerverifikasi())
            throw new IllegalStateException("Pelanggan belum terverifikasi.");
        if (kendaraan == null)
            throw new IllegalArgumentException("Pilih kendaraan terlebih dahulu.");
        if (mulai == null || selesai == null || !selesai.isAfter(mulai))
            throw new IllegalArgumentException("Tanggal selesai harus setelah tanggal mulai.");

        long hari = ChronoUnit.DAYS.between(mulai, selesai);
        this.kode = kode;
        this.pelanggan = pelanggan;
        this.kendaraan = kendaraan.getMerek() + " (" + kendaraan.getNomorPolisi() + ")";
        this.mulai = mulai;
        this.selesai = selesai;
        this.totalBiaya = kendaraan.hitungBiayaSewa((int) hari) + (pakaiSupir ? 50000.0 * hari : 0);
    }

    public TransaksiSewa(String kode, Pelanggan pelanggan, String kendaraan, double tarifHarian,
                         LocalDate mulai, LocalDate selesai, boolean pakaiSupir) {
        if (pelanggan == null || !pelanggan.isTerverifikasi())
            throw new IllegalStateException("Pelanggan belum terverifikasi.");
        if (mulai == null || selesai == null || !selesai.isAfter(mulai))
            throw new IllegalArgumentException("Tanggal selesai harus setelah tanggal mulai.");

        long hari = ChronoUnit.DAYS.between(mulai, selesai);
        this.kode = kode;
        this.pelanggan = pelanggan;
        this.kendaraan = kendaraan;
        this.mulai = mulai;
        this.selesai = selesai;
        this.totalBiaya = hari * (tarifHarian + (pakaiSupir ? 50000 : 0));
    }

    public String getKode() { return kode; }
    public String getNamaPelanggan() { return pelanggan.getNama(); }
    public String getKendaraan() { return kendaraan; }
    public LocalDate getMulai() { return mulai; }
    public LocalDate getSelesai() { return selesai; }
    public double getTotalBiaya() { return totalBiaya; }
}