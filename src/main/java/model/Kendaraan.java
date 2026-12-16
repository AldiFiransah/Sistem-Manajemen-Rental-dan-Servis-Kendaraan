/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public abstract class Kendaraan {
    private String nomorPolisi;
    private String merek;
    private int tahun;
    private double tarifHarian;
    private String status; // "Tersedia", "Disewa", "Dalam Servis"

    public Kendaraan(String nomorPolisi, String merek, int tahun, double tarifHarian, String status) {
        this.nomorPolisi = nomorPolisi;
        this.merek = merek;
        this.tahun = tahun;
        this.tarifHarian = tarifHarian;
        this.status = status;
    }

    public String getNomorPolisi() { return nomorPolisi; }
    public String getMerek() { return merek; }
    public int getTahun() { return tahun; }
    public double getTarifHarian() { return tarifHarian; }
    public String getStatus() { return status; }

    public void setMerek(String merek) {
        if (merek != null && !merek.trim().isEmpty()) {
            this.merek = merek.trim();
        }
    }

    public void setTahun(int tahun) {
        if (tahun >= 1990 && tahun <= 2030) {
            this.tahun = tahun;
        }
    }

    public void setTarifHarian(double tarifHarian) {
        if (tarifHarian > 0) {
            this.tarifHarian = tarifHarian;
        }
    }

    public void setStatus(String status) {
        if (status.equals("Tersedia") || status.equals("Disewa") || status.equals("Dalam Servis")) {
            this.status = status;
        }
    }

    public abstract String getJenisKendaraan();
    public abstract double hitungBiayaSewa(int jumlahHari);
}