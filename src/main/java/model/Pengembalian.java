package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Pengembalian {
    private String idPengembalian;
    private TransaksiSewa transaksi;
    private LocalDate tanggalAktualKembali;
    private long hariTerlambat;
    private double dendaTerlambat;
    private double dendaKerusakan;
    private double totalAkhir;
    private String catatanKondisi;

    public Pengembalian(String idPengembalian, TransaksiSewa transaksi,
                        LocalDate tanggalAktualKembali, double dendaKerusakan, String catatanKondisi) {
        if (transaksi == null) {
            throw new IllegalArgumentException("Transaksi tidak boleh kosong.");
        }
        if (tanggalAktualKembali == null) {
            throw new IllegalArgumentException("Tanggal pengembalian wajib diisi.");
        }

        this.idPengembalian = idPengembalian;
        this.transaksi = transaksi;
        this.tanggalAktualKembali = tanggalAktualKembali;
        this.dendaKerusakan = Math.max(0, dendaKerusakan);
        this.catatanKondisi = (catatanKondisi == null || catatanKondisi.trim().isEmpty())
                ? "Baik / Normal" : catatanKondisi.trim();

        long selisih = ChronoUnit.DAYS.between(transaksi.getSelesai(), tanggalAktualKembali);
        this.hariTerlambat = Math.max(0, selisih);
        this.dendaTerlambat = this.hariTerlambat * 50000.0;
        this.totalAkhir = transaksi.getTotalBiaya() + this.dendaTerlambat + this.dendaKerusakan;
    }

    public static double hitungEstimasiDenda(TransaksiSewa trx, LocalDate tglAktual) {
        if (trx == null || tglAktual == null) return 0;
        long selisih = ChronoUnit.DAYS.between(trx.getSelesai(), tglAktual);
        return Math.max(0, selisih) * 50000.0;
    }

    public String getIdPengembalian() { return idPengembalian; }
    public TransaksiSewa getTransaksi() { return transaksi; }
    public LocalDate getTanggalAktualKembali() { return tanggalAktualKembali; }
    public long getHariTerlambat() { return hariTerlambat; }
    public double getDendaTerlambat() { return dendaTerlambat; }
    public double getDendaKerusakan() { return dendaKerusakan; }
    public double getTotalAkhir() { return totalAkhir; }
    public String getCatatanKondisi() { return catatanKondisi; }
}