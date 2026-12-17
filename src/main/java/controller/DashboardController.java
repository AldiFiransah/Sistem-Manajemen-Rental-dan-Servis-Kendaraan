/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.DataStore;
import model.Kendaraan;
import model.User;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

public class DashboardController {

    @FXML private Label lblUserInfo;
    @FXML private Label lblRoleBadge;

    @FXML private Button btnMenuKendaraan;
    @FXML private Button btnMenuLaporan;

    @FXML private Label lblTotalArmada;
    @FXML private Label lblTersedia;
    @FXML private Label lblDisewa;
    @FXML private Label lblServis;

    @FXML private TableView<Kendaraan> tblArmada;
    @FXML private TableColumn<Kendaraan, String> colNopol;
    @FXML private TableColumn<Kendaraan, String> colJenis;
    @FXML private TableColumn<Kendaraan, String> colMerek;
    @FXML private TableColumn<Kendaraan, Integer> colTahun;
    @FXML private TableColumn<Kendaraan, String> colTarif;
    @FXML private TableColumn<Kendaraan, String> colStatus;

    @FXML
    public void initialize() {
        terapkanHakAkses();
        inisialisasiTabel();
        refreshStatistik();
    }

    private void terapkanHakAkses() {
        User user = DataStore.getCurrentUser();
        if (user != null) {
            lblUserInfo.setText(user.getNamaLengkap());
            lblRoleBadge.setText("Hak Akses: " + user.getRole());

            if (!user.getRole().equalsIgnoreCase("Admin")) {
                btnMenuKendaraan.setDisable(true);
                btnMenuKendaraan.setText("🔒 Katalog Kendaraan (Admin)");
                btnMenuLaporan.setDisable(true);
                btnMenuLaporan.setText("🔒 Laporan Keuangan (Admin)");
            }
        }
    }

    private void inisialisasiTabel() {
        NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

        colNopol.setCellValueFactory(new PropertyValueFactory<>("nomorPolisi"));
        colJenis.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getJenisKendaraan()));
        colMerek.setCellValueFactory(new PropertyValueFactory<>("merek"));
        colTahun.setCellValueFactory(new PropertyValueFactory<>("tahun"));
        colTarif.setCellValueFactory(data ->
                new SimpleStringProperty(rupiah.format(data.getValue().getTarifHarian())));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        tblArmada.setItems(DataStore.getDaftarKendaraan());
    }

    @FXML
    private void refreshStatistik() {
        ObservableList<Kendaraan> list = DataStore.getDaftarKendaraan();
        int total = list.size();
        int tersedia = 0;
        int disewa = 0;
        int servis = 0;

        for (Kendaraan k : list) {
            switch (k.getStatus()) {
                case "Tersedia": tersedia++; break;
                case "Disewa": disewa++; break;
                case "Dalam Servis": servis++; break;
            }
        }

        lblTotalArmada.setText(String.valueOf(total));
        lblTersedia.setText(String.valueOf(tersedia));
        lblDisewa.setText(String.valueOf(disewa));
        lblServis.setText(String.valueOf(servis));
        tblArmada.refresh();
    }

    @FXML
    private void bukaMenuKendaraan(ActionEvent event) {
        pindahHalaman(event, "/Kendaraan.fxml", "Katalog & Manajemen Armada Kendaraan");
    }

    @FXML
    private void bukaMenuServis(ActionEvent event) {
        pindahHalaman(event, "/Servis.fxml", "Detail & Status Servis Kendaraan");
    }

    @FXML
    private void bukaMenuLain(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        String teks = sumber.getText();

        if (teks.contains("Data Pelanggan")) {
            pindahHalaman(event, "/Pelanggan.fxml", "Data Pelanggan & Verifikasi");
        } else if (teks.contains("Transaksi Penyewaan")) {
            pindahHalaman(event, "/TransaksiSewa.fxml", "Form Transaksi Penyewaan");
        } else if (teks.contains("Pengembalian")) {
            pindahHalaman(event, "/Pengembalian.fxml", "Pengembalian & Hitung Denda");
        } else if (teks.contains("Laporan Keuangan")) {
            pindahHalaman(event, "/Laporan.fxml", "Laporan Keuangan & Riwayat Transaksi");
        } else {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Navigasi Halaman Anggota");
            info.setHeaderText("Menuju: " + teks);
            info.setContentText("Hubungkan tombol ini dengan FXMLLoader ke file .fxml milik anggota lain.");
            info.showAndWait();
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        DataStore.logout();
        pindahHalaman(event, "/Login.fxml", "Login - Sistem Manajemen Rental & Servis Kendaraan");
    }

    private void pindahHalaman(ActionEvent event, String fxmlPath, String judul) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(judul);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}