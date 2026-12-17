package controller;

import javafx.beans.property.SimpleStringProperty;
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
import model.Pengembalian;
import model.TransaksiSewa;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public class PengembalianController {

    @FXML private ComboBox<TransaksiSewa> cmbTransaksi;
    @FXML private TextField txtRencanaKembali;
    @FXML private DatePicker dpTanggalAktual;
    @FXML private TextField txtDendaKerusakan;
    @FXML private TextField txtCatatan;

    @FXML private Label lblHariTelat;
    @FXML private Label lblDendaTelat;
    @FXML private Label lblBiayaSewa;
    @FXML private Label lblTotalAkhir;

    @FXML private TableView<Pengembalian> tblPengembalian;
    @FXML private TableColumn<Pengembalian, String> colId;
    @FXML private TableColumn<Pengembalian, String> colKodeTrx;
    @FXML private TableColumn<Pengembalian, String> colPelanggan;
    @FXML private TableColumn<Pengembalian, String> colKendaraan;
    @FXML private TableColumn<Pengembalian, String> colTglKembali;
    @FXML private TableColumn<Pengembalian, String> colDenda;
    @FXML private TableColumn<Pengembalian, String> colTotal;

    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    @FXML
    public void initialize() {
        dpTanggalAktual.setValue(LocalDate.now());
        muatTransaksiAktif();

        cmbTransaksi.setConverter(new StringConverter<>() {
            @Override
            public String toString(TransaksiSewa t) {
                return t == null ? "" : t.getKode() + " - " + t.getNamaPelanggan() + " (" + t.getKendaraan() + ")";
            }

            @Override
            public TransaksiSewa fromString(String s) { return null; }
        });

        colId.setCellValueFactory(new PropertyValueFactory<>("idPengembalian"));
        colKodeTrx.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTransaksi().getKode()));
        colPelanggan.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTransaksi().getNamaPelanggan()));
        colKendaraan.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTransaksi().getKendaraan()));
        colTglKembali.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTanggalAktualKembali().toString()));
        colDenda.setCellValueFactory(data -> new SimpleStringProperty(
                rupiah.format(data.getValue().getDendaTerlambat() + data.getValue().getDendaKerusakan())
        ));
        colTotal.setCellValueFactory(data -> new SimpleStringProperty(rupiah.format(data.getValue().getTotalAkhir())));

        tblPengembalian.setItems(DataStore.getDaftarPengembalian());
    }

    private void muatTransaksiAktif() {
        ObservableList<TransaksiSewa> aktif = FXCollections.observableArrayList();
        for (TransaksiSewa t : TransaksiSewaController.daftarTransaksi) {
            if (!DataStore.sudahDikembalikan(t.getKode())) {
                aktif.add(t);
            }
        }
        cmbTransaksi.setItems(aktif);
    }

    @FXML
    private void hitungOtomatis() {
        TransaksiSewa trx = cmbTransaksi.getValue();
        LocalDate tglAktual = dpTanggalAktual.getValue();

        if (trx == null) {
            txtRencanaKembali.clear();
            lblHariTelat.setText("0 hari");
            lblDendaTelat.setText("Rp 0");
            lblBiayaSewa.setText("Rp 0");
            lblTotalAkhir.setText("Rp 0");
            return;
        }

        txtRencanaKembali.setText(trx.getSelesai().toString());
        long telat = (tglAktual == null) ? 0 : Math.max(0, ChronoUnit.DAYS.between(trx.getSelesai(), tglAktual));
        double dendaTelat = Pengembalian.hitungEstimasiDenda(trx, tglAktual);
        double dendaRusak = parseDendaKerusakan();
        double total = trx.getTotalBiaya() + dendaTelat + dendaRusak;

        lblHariTelat.setText(telat + " hari");
        lblDendaTelat.setText(rupiah.format(dendaTelat));
        lblBiayaSewa.setText(rupiah.format(trx.getTotalBiaya()));
        lblTotalAkhir.setText(rupiah.format(total));
    }

    @FXML
    private void handleSimpanPengembalian() {
        TransaksiSewa trx = cmbTransaksi.getValue();
        LocalDate tglAktual = dpTanggalAktual.getValue();

        if (trx == null || tglAktual == null) {
            tampilkanPesan(Alert.AlertType.WARNING, "Pilih transaksi aktif dan tanggal pengembalian.");
            return;
        }

        double dendaRusak = parseDendaKerusakan();
        String id = String.format("KMB-%03d", DataStore.getDaftarPengembalian().size() + 1);
        Pengembalian baru = new Pengembalian(id, trx, tglAktual, dendaRusak, txtCatatan.getText());
        DataStore.tambahPengembalian(baru);

        muatTransaksiAktif();
        cmbTransaksi.setValue(null);
        txtDendaKerusakan.setText("0");
        txtCatatan.clear();
        hitungOtomatis();

        tampilkanPesan(Alert.AlertType.INFORMATION,
                "Pengembalian " + id + " berhasil disimpan!\nTotal yang dibayar: " + rupiah.format(baru.getTotalAkhir()));
    }

    private double parseDendaKerusakan() {
        try {
            String teks = txtDendaKerusakan.getText().trim();
            return teks.isEmpty() ? 0 : Math.max(0, Double.parseDouble(teks));
        } catch (NumberFormatException e) {
            return 0;
        }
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