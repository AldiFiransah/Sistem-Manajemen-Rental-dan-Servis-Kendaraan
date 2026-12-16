/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Lenovo
 */
public class User {
    private String username;
    private String password;
    private String namaLengkap;
    private String role; // "Admin" atau "Staff"

    public User(String username, String password, String namaLengkap, String role) {
        this.username = username;
        this.password = password;
        this.namaLengkap = namaLengkap;
        this.role = role;
    }

    // Encapsulation: Getter untuk atribut private
    public String getUsername() { return username; }
    public String getNamaLengkap() { return namaLengkap; }
    public String getRole() { return role; }

    public boolean cekPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }
}
