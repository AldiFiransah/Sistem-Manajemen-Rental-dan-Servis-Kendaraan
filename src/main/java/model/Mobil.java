/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Lenovo
 */
public class Mobil extends Kendaraan {
    public Mobil(String nomorPolisi, String merek, int tahun, double tarifHarian, String status) {
        super(nomorPolisi, merek, tahun, tarifHarian, status);
    }

    @Override
    public String getJenisKendaraan() { return "Mobil"; }

    @Override
    public double hitungBiayaSewa(int jumlahHari) {
        return getTarifHarian() * jumlahHari;
    }
    
}
