/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Lenovo
 */
public class Motor extends Kendaraan {
    public Motor(String nomorPolisi, String merek, int tahun, double tarifHarian, String status) {
        super(nomorPolisi, merek, tahun, tarifHarian, status);
    }

    @Override
    public String getJenisKendaraan() { return "Motor"; }

    @Override
    public double hitungBiayaSewa(int jumlahHari) {
        return getTarifHarian() * jumlahHari;
    }
    
}
