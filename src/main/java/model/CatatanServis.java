/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class CatatanServis {
    private String idServis;
    private Kendaraan kendaraan;
    private String tanggal;
    private String keluhan;
    private double biayaServis;
    private String statusServis; // "Proses" atau "Selesai"

    public CatatanServis(String idServis, Kendaraan kendaraan, String tanggal, String keluhan, double biayaServis) {
        this.idServis = idServis;
        this.kendaraan = kendaraan;
        this.tanggal = tanggal;
        this.keluhan = keluhan;
        this.biayaServis = biayaServis;
        this.statusServis = "Proses";
    }

    public String getIdServis() { return idServis; }
    public Kendaraan getKendaraan() { return kendaraan; }
    public String getTanggal() { return tanggal; }
    public String getKeluhan() { return keluhan; }
    public double getBiayaServis() { return biayaServis; }
    public String getStatusServis() { return statusServis; }

    public void selesaikanServis() {
        this.statusServis = "Selesai";
        if (this.kendaraan != null) {
            this.kendaraan.setStatus("Tersedia");
        }
    }
}