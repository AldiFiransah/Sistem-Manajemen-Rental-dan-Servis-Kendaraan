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
import javafx.util.StringConverter;
import model.DataStore;
import model.Kendaraan;
import model.Pelanggan;
import model.TransaksiSewa;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class TransaksiSewaController {
    @FXML private TextField txtKode;
    @FXML private ComboBox<Pelanggan> cmbPelanggan;
    @FXML private ComboBox<Kendaraan> cmbKendaraan;
    @FXML private DatePicker dpMulai, dpSelesai;
    @FXML private CheckBox chkSupir;
    @FXML private Label lblEstimasi, lblPesan;
    @FXML private TableView<TransaksiSewa> tblTransaksi;
    @FXML private TableColumn<TransaksiSewa, String> colKode, colPelanggan, colKendaraan;
    @FXML private TableColumn<TransaksiSewa, LocalDate> colMulai, colSelesai;
    @FXML private TableColumn<TransaksiSewa, Double> colTotal;

    public static final ObservableList<TransaksiSewa> daftarTransaksi = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colKode.setCellValueFactory(new PropertyValueFactory<>("kode"));
        colPelanggan.setCellValueFactory(new PropertyValueFactory<>("namaPelanggan"));
        colKendaraan.setCellValueFactory(new PropertyValueFactory<>("kendaraan"));
        colMulai.setCellValueFactory(new PropertyValueFactory<>("mulai"));
        colSelesai.setCellValueFactory(new PropertyValueFactory<>("selesai"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalBiaya"));

        cmbPelanggan.setItems(PelangganController.daftarPelanggan.filtered(Pelanggan::isTerverifikasi));
        cmbKendaraan.setConverter(new StringConverter<>() {
            @Override
            public String toString(Kendaraan k) {
                return k == null ? "" : k.getNomorPolisi() + " - " + k.getMerek() + " (" + k.getJenisKendaraan() + ")";
            }

            @Override
            public Kendaraan fromString(String s) {
                return null;
            }
        });
        muatKendaraanTersedia();

        dpMulai.setValue(LocalDate.now());
        dpSelesai.setValue(LocalDate.now().plusDays(1));
        tblTransaksi.setItems(daftarTransaksi);

        txtKode.setText(String.format("TRX-%03d", daftarTransaksi.size() + 1));
        hitungEstimasi();
    }

    private void muatKendaraanTersedia() {
        cmbKendaraan.setItems(DataStore.getDaftarKendaraan().filtered(k -> "Tersedia".equals(k.getStatus())));
    }

    @FXML
    private void hitungEstimasi() {
        Kendaraan unit = cmbKendaraan.getValue();
        LocalDate mulai = dpMulai.getValue();
        LocalDate selesai = dpSelesai.getValue();

        if (unit != null && mulai != null && selesai != null && selesai.isAfter(mulai)) {
            long hari = ChronoUnit.DAYS.between(mulai, selesai);
            double total = unit.hitungBiayaSewa((int) hari) + (chkSupir.isSelected() ? 50000.0 * hari : 0);
            lblEstimasi.setText("Total (" + hari + " hari): Rp " + (long) total);
        } else {
            lblEstimasi.setText("Total: Rp 0");
        }
    }

    @FXML
    private void prosesSewa() {
        try {
            Kendaraan unit = cmbKendaraan.getValue();
            if (unit == null) throw new IllegalArgumentException("Pilih kendaraan terlebih dahulu.");

            TransaksiSewa trx = new TransaksiSewa(
                txtKode.getText(), cmbPelanggan.getValue(), unit,
                dpMulai.getValue(), dpSelesai.getValue(), chkSupir.isSelected()
            );
            daftarTransaksi.add(trx);
            unit.setStatus("Disewa");
            cmbKendaraan.setValue(null);
            muatKendaraanTersedia();
            hitungEstimasi();

            txtKode.setText(String.format("TRX-%03d", daftarTransaksi.size() + 1));
            lblPesan.setStyle("-fx-text-fill: green;");
            lblPesan.setText("Transaksi berhasil disimpan.");
        } catch (Exception e) {
            lblPesan.setStyle("-fx-text-fill: red;");
            lblPesan.setText(e.getMessage());
        }
    }

    @FXML
    private void kembaliPelanggan() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/Pelanggan.fxml"));
        Stage stage = (Stage) tblTransaksi.getScene().getWindow();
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