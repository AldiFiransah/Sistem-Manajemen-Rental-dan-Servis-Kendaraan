/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import model.CatatanServis;
import model.DataStore;
import model.Kendaraan;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

public class ServisController {

    @FXML private ComboBox<Kendaraan> cmbKendaraan;
    @FXML private DatePicker dpTanggal;
    @FXML private TextField txtKeluhan;
    @FXML private TextField txtBiaya;

    @FXML private TableView<CatatanServis> tblServis;
    @FXML private TableColumn<CatatanServis, String> colId;
    @FXML private TableColumn<CatatanServis, String> colNopol;
    @FXML private TableColumn<CatatanServis, String> colMerek;
    @FXML private TableColumn<CatatanServis, String> colTanggal;
    @FXML private TableColumn<CatatanServis, String> colKeluhan;
    @FXML private TableColumn<CatatanServis, String> colBiaya;
    @FXML private TableColumn<CatatanServis, String> colStatus;

    @FXML
    public void initialize() {
        dpTanggal.setValue(LocalDate.now());
        cmbKendaraan.setItems(DataStore.getDaftarKendaraan());
        cmbKendaraan.setConverter(new StringConverter<>() {
            @Override
            public String toString(Kendaraan k) {
                return k == null ? "" : k.getNomorPolisi() + " - " + k.getMerek() + " (" + k.getStatus() + ")";
            }

            @Override
            public Kendaraan fromString(String s) { return null; }
        });

        NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        colId.setCellValueFactory(new PropertyValueFactory<>("idServis"));
        colNopol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getKendaraan().getNomorPolisi()));
        colMerek.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getKendaraan().getMerek()));
        colTanggal.setCellValueFactory(new PropertyValueFactory<>("tanggal"));
        colKeluhan.setCellValueFactory(new PropertyValueFactory<>("keluhan"));
        colBiaya.setCellValueFactory(data -> new SimpleStringProperty(rupiah.format(data.getValue().getBiayaServis())));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("statusServis"));

        tblServis.setItems(DataStore.getDaftarServis());
    }

    @FXML
    private void handleMasukServis() {
        Kendaraan dipilih = cmbKendaraan.getValue();
        LocalDate tgl = dpTanggal.getValue();
        String keluhan = txtKeluhan.getText().trim();

        if (dipilih == null || tgl == null || keluhan.isEmpty()) {
            tampilkanPesan(Alert.AlertType.WARNING, "Pilih kendaraan, tanggal, dan isi keluhan servis.");
            return;
        }
        if (dipilih.getStatus().equals("Disewa")) {
            tampilkanPesan(Alert.AlertType.ERROR, "Kendaraan sedang disewa, tidak bisa dimasukkan ke servis.");
            return;
        }

        try {
            double biaya = Double.parseDouble(txtBiaya.getText().trim());
            String id = String.format("SRV-%03d", DataStore.getDaftarServis().size() + 1);
            CatatanServis baru = new CatatanServis(id, dipilih, tgl.toString(), keluhan, biaya);
            DataStore.tambahServis(baru);

            txtKeluhan.clear();
            txtBiaya.clear();
            cmbKendaraan.setValue(null);
            tampilkanPesan(Alert.AlertType.INFORMATION, "Unit berhasil dimasukkan ke antrean servis.");
        } catch (NumberFormatException e) {
            tampilkanPesan(Alert.AlertType.ERROR, "Estimasi biaya harus berupa angka.");
        }
    }

    @FXML
    private void handleSelesaiServis() {
        CatatanServis dipilih = tblServis.getSelectionModel().getSelectedItem();
        if (dipilih == null) {
            tampilkanPesan(Alert.AlertType.WARNING, "Pilih data servis pada tabel terlebih dahulu.");
            return;
        }
        if (dipilih.getStatusServis().equals("Selesai")) {
            tampilkanPesan(Alert.AlertType.INFORMATION, "Servis ini sudah berstatus Selesai.");
            return;
        }

        DataStore.selesaikanServis(dipilih);
        tblServis.refresh();
        tampilkanPesan(Alert.AlertType.INFORMATION, "Servis selesai! Status kendaraan kembali Tersedia.");
    }

    @FXML
    private void kembaliKeDashboard(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Dashboard.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Dashboard Utama - Sistem Manajemen Rental & Servis Kendaraan");
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            tampilkanPesan(Alert.AlertType.ERROR, "Gagal kembali ke Dashboard: " + e.getMessage());
        }
    }

    private void tampilkanPesan(Alert.AlertType tipe, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}