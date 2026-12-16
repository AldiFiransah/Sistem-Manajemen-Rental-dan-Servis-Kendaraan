package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.Pelanggan;
import model.TransaksiSewa;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

public class TransaksiSewaController {
    @FXML private TextField txtKode;
    @FXML private ComboBox<Pelanggan> cmbPelanggan;
    @FXML private ComboBox<String> cmbKendaraan;
    @FXML private DatePicker dpMulai, dpSelesai;
    @FXML private CheckBox chkSupir;
    @FXML private Label lblEstimasi, lblPesan;
    @FXML private TableView<TransaksiSewa> tblTransaksi;
    @FXML private TableColumn<TransaksiSewa, String> colKode, colPelanggan, colKendaraan;
    @FXML private TableColumn<TransaksiSewa, LocalDate> colMulai, colSelesai;
    @FXML private TableColumn<TransaksiSewa, Double> colTotal;

    public static final ObservableList<TransaksiSewa> daftarTransaksi = FXCollections.observableArrayList();
    private final Map<String, Double> tarifArmada = new LinkedHashMap<>();

    @FXML
    public void initialize() {
        colKode.setCellValueFactory(new PropertyValueFactory<>("kode"));
        colPelanggan.setCellValueFactory(new PropertyValueFactory<>("namaPelanggan"));
        colKendaraan.setCellValueFactory(new PropertyValueFactory<>("kendaraan"));
        colMulai.setCellValueFactory(new PropertyValueFactory<>("mulai"));
        colSelesai.setCellValueFactory(new PropertyValueFactory<>("selesai"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalBiaya"));

        tarifArmada.put("Toyota Avanza", 350000.0);
        tarifArmada.put("Honda Vario", 100000.0);
        tarifArmada.put("Isuzu Elf", 750000.0);

        cmbPelanggan.setItems(PelangganController.daftarPelanggan.filtered(Pelanggan::isTerverifikasi));
        cmbKendaraan.setItems(FXCollections.observableArrayList(tarifArmada.keySet()));

        dpMulai.setValue(LocalDate.now());
        dpSelesai.setValue(LocalDate.now().plusDays(1));
        tblTransaksi.setItems(daftarTransaksi);

        txtKode.setText(String.format("TRX-%03d", daftarTransaksi.size() + 1));
        hitungEstimasi();
    }

    @FXML
    private void hitungEstimasi() {
        String unit = cmbKendaraan.getValue();
        LocalDate mulai = dpMulai.getValue();
        LocalDate selesai = dpSelesai.getValue();

        if (unit != null && mulai != null && selesai != null && selesai.isAfter(mulai)) {
            long hari = ChronoUnit.DAYS.between(mulai, selesai);
            double total = hari * (tarifArmada.get(unit) + (chkSupir.isSelected() ? 50000 : 0));
            lblEstimasi.setText("Total (" + hari + " hari): Rp " + (long) total);
        } else {
            lblEstimasi.setText("Total: Rp 0");
        }
    }

    @FXML
    private void prosesSewa() {
        try {
            String unit = cmbKendaraan.getValue();
            if (unit == null) throw new IllegalArgumentException("Pilih kendaraan terlebih dahulu.");

            TransaksiSewa trx = new TransaksiSewa(
                txtKode.getText(), cmbPelanggan.getValue(), unit, tarifArmada.get(unit),
                dpMulai.getValue(), dpSelesai.getValue(), chkSupir.isSelected()
            );
            daftarTransaksi.add(trx);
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
}