package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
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
import model.Minibus;
import model.Mobil;
import model.Motor;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

public class KendaraanController {

    @FXML private ComboBox<String> cmbJenis;
    @FXML private TextField txtNopol;
    @FXML private TextField txtMerek;
    @FXML private TextField txtTahun;
    @FXML private TextField txtTarif;
    @FXML private ComboBox<String> cmbStatus;

    @FXML private TableView<Kendaraan> tblKendaraan;
    @FXML private TableColumn<Kendaraan, String> colNopol;
    @FXML private TableColumn<Kendaraan, String> colJenis;
    @FXML private TableColumn<Kendaraan, String> colMerek;
    @FXML private TableColumn<Kendaraan, Integer> colTahun;
    @FXML private TableColumn<Kendaraan, String> colTarif;
    @FXML private TableColumn<Kendaraan, String> colStatus;

    @FXML
    public void initialize() {
        cmbJenis.setItems(FXCollections.observableArrayList("Mobil", "Motor", "Minibus"));
        cmbStatus.setItems(FXCollections.observableArrayList("Tersedia", "Disewa", "Dalam Servis"));
        cmbStatus.setValue("Tersedia");

        NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
        colNopol.setCellValueFactory(new PropertyValueFactory<>("nomorPolisi"));
        colJenis.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getJenisKendaraan()));
        colMerek.setCellValueFactory(new PropertyValueFactory<>("merek"));
        colTahun.setCellValueFactory(new PropertyValueFactory<>("tahun"));
        colTarif.setCellValueFactory(data -> new SimpleStringProperty(rupiah.format(data.getValue().getTarifHarian())));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        tblKendaraan.setItems(DataStore.getDaftarKendaraan());

        tblKendaraan.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, baru) -> {
            if (baru != null) {
                cmbJenis.setValue(baru.getJenisKendaraan());
                txtNopol.setText(baru.getNomorPolisi());
                txtNopol.setDisable(true);
                txtMerek.setText(baru.getMerek());
                txtTahun.setText(String.valueOf(baru.getTahun()));
                txtTarif.setText(String.valueOf((long) baru.getTarifHarian()));
                cmbStatus.setValue(baru.getStatus());
            }
        });
    }

    @FXML
    private void handleTambah() {
        String jenis = cmbJenis.getValue();
        String nopol = txtNopol.getText().trim().toUpperCase();
        String merek = txtMerek.getText().trim();
        String status = cmbStatus.getValue();

        if (jenis == null || nopol.isEmpty() || merek.isEmpty() || status == null) {
            tampilkanPesan(Alert.AlertType.WARNING, "Lengkapi semua data kendaraan terlebih dahulu.");
            return;
        }

        Integer tahun = parseTahun(txtTahun.getText().trim());
        Double tarif = parseTarif(txtTarif.getText().trim());
        if (tahun == null || tarif == null) {
            return;
        }

        Kendaraan baru = buatKendaraan(jenis, nopol, merek, tahun, tarif, status);
        if (baru == null) {
            tampilkanPesan(Alert.AlertType.ERROR, "Jenis kendaraan tidak valid.");
            return;
        }

        if (!DataStore.tambahKendaraan(baru)) {
            tampilkanPesan(Alert.AlertType.ERROR, "Nomor polisi " + nopol + " sudah terdaftar.");
            return;
        }

        handleReset();
        tampilkanPesan(Alert.AlertType.INFORMATION, "Kendaraan berhasil ditambahkan.");
    }

    @FXML
    private void handleUbah() {
        Kendaraan dipilih = tblKendaraan.getSelectionModel().getSelectedItem();
        if (dipilih == null) {
            tampilkanPesan(Alert.AlertType.WARNING, "Pilih kendaraan pada tabel terlebih dahulu.");
            return;
        }

        String jenis = cmbJenis.getValue();
        String merek = txtMerek.getText().trim();
        String status = cmbStatus.getValue();

        if (jenis == null || merek.isEmpty() || status == null) {
            tampilkanPesan(Alert.AlertType.WARNING, "Lengkapi semua data kendaraan terlebih dahulu.");
            return;
        }

        Integer tahun = parseTahun(txtTahun.getText().trim());
        Double tarif = parseTarif(txtTarif.getText().trim());
        if (tahun == null || tarif == null) {
            return;
        }

        if (!dipilih.getJenisKendaraan().equals(jenis)) {
            int idx = DataStore.getDaftarKendaraan().indexOf(dipilih);
            Kendaraan pengganti = buatKendaraan(jenis, dipilih.getNomorPolisi(), merek, tahun, tarif, status);
            if (idx >= 0 && pengganti != null) {
                DataStore.getDaftarKendaraan().set(idx, pengganti);
            }
        } else {
            dipilih.setMerek(merek);
            dipilih.setTahun(tahun);
            dipilih.setTarifHarian(tarif);
            dipilih.setStatus(status);
            tblKendaraan.refresh();
        }

        handleReset();
        tampilkanPesan(Alert.AlertType.INFORMATION, "Data kendaraan berhasil diperbarui.");
    }

    @FXML
    private void handleHapus() {
        Kendaraan dipilih = tblKendaraan.getSelectionModel().getSelectedItem();
        if (dipilih == null) {
            tampilkanPesan(Alert.AlertType.WARNING, "Pilih kendaraan pada tabel terlebih dahulu.");
            return;
        }

        if (!DataStore.hapusKendaraan(dipilih)) {
            tampilkanPesan(Alert.AlertType.ERROR, "Kendaraan sedang disewa, tidak dapat dihapus.");
            return;
        }

        handleReset();
        tampilkanPesan(Alert.AlertType.INFORMATION, "Kendaraan berhasil dihapus.");
    }

    @FXML
    private void handleReset() {
        cmbJenis.setValue(null);
        txtNopol.clear();
        txtNopol.setDisable(false);
        txtMerek.clear();
        txtTahun.clear();
        txtTarif.clear();
        cmbStatus.setValue("Tersedia");
        tblKendaraan.getSelectionModel().clearSelection();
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

    private Kendaraan buatKendaraan(String jenis, String nopol, String merek, int tahun, double tarif, String status) {
        return switch (jenis) {
            case "Mobil" -> new Mobil(nopol, merek, tahun, tarif, status);
            case "Motor" -> new Motor(nopol, merek, tahun, tarif, status);
            case "Minibus" -> new Minibus(nopol, merek, tahun, tarif, status);
            default -> null;
        };
    }

    private Integer parseTahun(String teks) {
        try {
            int tahun = Integer.parseInt(teks);
            if (tahun < 1990 || tahun > 2030) {
                tampilkanPesan(Alert.AlertType.ERROR, "Tahun keluaran harus antara 1990 hingga 2030.");
                return null;
            }
            return tahun;
        } catch (NumberFormatException e) {
            tampilkanPesan(Alert.AlertType.ERROR, "Tahun keluaran harus berupa angka.");
            return null;
        }
    }

    private Double parseTarif(String teks) {
        try {
            double tarif = Double.parseDouble(teks);
            if (tarif <= 0) {
                tampilkanPesan(Alert.AlertType.ERROR, "Tarif harian harus lebih dari 0.");
                return null;
            }
            return tarif;
        } catch (NumberFormatException e) {
            tampilkanPesan(Alert.AlertType.ERROR, "Tarif harian harus berupa angka.");
            return null;
        }
    }

    private void tampilkanPesan(Alert.AlertType tipe, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}
