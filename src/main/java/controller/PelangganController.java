package controller;

import javafx.collections.FXCollections;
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
import model.Pelanggan;

import java.io.IOException;

public class PelangganController {
    @FXML private TextField txtId, txtNik, txtNama, txtTelepon, txtSim;
    @FXML private CheckBox chkVerif;
    @FXML private Label lblPesan;
    @FXML private TableView<Pelanggan> tblPelanggan;
    @FXML private TableColumn<Pelanggan, String> colId, colNik, colNama, colTelp, colSim, colStatus;

    public static final ObservableList<Pelanggan> daftarPelanggan = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNik.setCellValueFactory(new PropertyValueFactory<>("nik"));
        colNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        colTelp.setCellValueFactory(new PropertyValueFactory<>("telepon"));
        colSim.setCellValueFactory(new PropertyValueFactory<>("noSim"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("statusText"));

        if (daftarPelanggan.isEmpty()) {
            daftarPelanggan.add(new Pelanggan("PLG-001", "1871011203040001", "Budi Santoso", "081234567890", "987654321012", true));
        }

        tblPelanggan.setItems(daftarPelanggan);
        resetForm();
    }

    private void resetForm() {
        txtId.setText(String.format("PLG-%03d", daftarPelanggan.size() + 1));
        txtNik.clear();
        txtNama.clear();
        txtTelepon.clear();
        txtSim.clear();
        chkVerif.setSelected(false);
    }

    @FXML
    private void simpanData() {
        try {
            Pelanggan p = new Pelanggan(
                txtId.getText(), txtNik.getText().trim(), txtNama.getText(),
                txtTelepon.getText().trim(), txtSim.getText().trim(), chkVerif.isSelected()
            );
            daftarPelanggan.add(p);
            lblPesan.setStyle("-fx-text-fill: green;");
            lblPesan.setText("Pelanggan tersimpan.");
            resetForm();
        } catch (IllegalArgumentException e) {
            lblPesan.setStyle("-fx-text-fill: red;");
            lblPesan.setText(e.getMessage());
        }
    }

    @FXML
    private void ubahData() {
        Pelanggan p = tblPelanggan.getSelectionModel().getSelectedItem();
        if (p == null) { lblPesan.setText("Pilih baris dulu."); return; }
        try {
            p.setNik(txtNik.getText().trim());
            p.setNama(txtNama.getText());
            p.setTelepon(txtTelepon.getText().trim());
            p.setNoSim(txtSim.getText().trim());
            p.setTerverifikasi(chkVerif.isSelected());
            tblPelanggan.refresh();
            lblPesan.setStyle("-fx-text-fill: green;");
            lblPesan.setText("Data diperbarui.");
            resetForm();
        } catch (IllegalArgumentException e) {
            lblPesan.setStyle("-fx-text-fill: red;");
            lblPesan.setText(e.getMessage());
        }
    }

    @FXML
    private void hapusData() {
        Pelanggan p = tblPelanggan.getSelectionModel().getSelectedItem();
        if (p != null) {
            daftarPelanggan.remove(p);
            resetForm();
        }
    }

    @FXML
    private void pilihBaris() {
        Pelanggan p = tblPelanggan.getSelectionModel().getSelectedItem();
        if (p != null) {
            txtId.setText(p.getId());
            txtNik.setText(p.getNik());
            txtNama.setText(p.getNama());
            txtTelepon.setText(p.getTelepon());
            txtSim.setText(p.getNoSim());
            chkVerif.setSelected(p.isTerverifikasi());
        }
    }

    @FXML
    private void bukaTransaksi() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/TransaksiSewa.fxml"));
        Stage stage = (Stage) tblPelanggan.getScene().getWindow();
        stage.setScene(new Scene(root));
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
            lblPesan.setStyle("-fx-text-fill: red;");
            lblPesan.setText("Gagal kembali ke Dashboard: " + e.getMessage());
        }
    }
}
