/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.ArrayList;
import java.util.List;

public class DataStore {
    private static User currentUser;
    private static final List<User> daftarUser = new ArrayList<>();
    private static final ObservableList<Kendaraan> daftarKendaraan = FXCollections.observableArrayList();

    static {
        daftarUser.add(new User("admin", "admin123", "Budi Santoso (Owner)", "Admin"));
        daftarUser.add(new User("staff", "staff123", "Siti Aminah (Kasir)", "Staff"));

        daftarKendaraan.add(new Mobil("BE 1234 AB", "Toyota Avanza", 2023, 350000, "Tersedia"));
        daftarKendaraan.add(new Mobil("BE 5678 CD", "Honda Brio", 2022, 300000, "Disewa"));
        daftarKendaraan.add(new Motor("BE 9012 EF", "Yamaha NMAX", 2024, 150000, "Tersedia"));
        daftarKendaraan.add(new Motor("BE 3456 GH", "Honda Vario 160", 2023, 120000, "Dalam Servis"));
        daftarKendaraan.add(new Minibus("BE 7890 IJ", "Toyota HiAce", 2022, 950000, "Tersedia"));
    }

    public static User autentikasi(String username, String password) {
        for (User u : daftarUser) {
            if (u.getUsername().equalsIgnoreCase(username) && u.cekPassword(password)) {
                currentUser = u;
                return u;
            }
        }
        return null;
    }

    public static User getCurrentUser() { return currentUser; }
    public static void logout() { currentUser = null; }
    public static ObservableList<Kendaraan> getDaftarKendaraan() { return daftarKendaraan; }
}

