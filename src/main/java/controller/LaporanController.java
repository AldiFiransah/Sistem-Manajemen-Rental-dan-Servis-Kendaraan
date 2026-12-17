package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.CatatanServis;
import model.DataStore;
import model.Pengembalian;
import model.TransaksiSewa;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

public class LaporanController {

    @FXML private Label lblPendapatanSewa;
    @FXML private Label lblPendapatanDenda;
    @FXML private Label lblBiayaServis;
    @FXML private Label lblLabaBersih;

    @FXML private TextField txtCari;
    @FXML private ComboBox<String> cmbStatus;

    @FXML private TableView<TransaksiSewa> tblLaporan;
    @FXML private TableColumn<TransaksiSewa, String> colKode;
    @FXML private TableColumn<TransaksiSewa, String> colPelanggan;
    @FXML private TableColumn<TransaksiSewa, String> colKendaraan;
    @FXML private TableColumn<TransaksiSewa, String> colMulai;
    @FXML private TableColumn<TransaksiSewa, String> colSelesai;
    @FXML private TableColumn<TransaksiSewa, String> colBiaya;
    @FXML private TableColumn<TransaksiSewa, String> colDenda;
    @FXML private TableColumn<TransaksiSewa, String> colStatus;

    private FilteredList<TransaksiSewa> filteredData;
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    @FXML
    public void initialize() {
        cmbStatus.setItems(FXCollections.observableArrayList("Semua", "Selesai", "Berjalan"));
        cmbStatus.setValue("Semua");

        colKode.setCellValueFactory(new PropertyValueFactory<>("kode"));
        colPelanggan.setCellValueFactory(new PropertyValueFactory<>("namaPelanggan"));
        colKendaraan.setCellValueFactory(new PropertyValueFactory<>("kendaraan"));
        colMulai.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMulai().toString()));
        colSelesai.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSelesai().toString()));
        colBiaya.setCellValueFactory(data -> new SimpleStringProperty(rupiah.format(data.getValue().getTotalBiaya())));
        colDenda.setCellValueFactory(data -> new SimpleStringProperty(rupiah.format(cariDenda(data.getValue().getKode()))));
        colStatus.setCellValueFactory(data -> new SimpleStringProperty(
                DataStore.sudahDikembalikan(data.getValue().getKode()) ? "Selesai" : "Berjalan"
        ));

        filteredData = new FilteredList<>(TransaksiSewaController.daftarTransaksi, p -> true);
        tblLaporan.setItems(filteredData);

        txtCari.textProperty().addListener((obs, o, n) -> terapkanFilter());
        cmbStatus.setOnAction(e -> terapkanFilter());

        refreshLaporan();
    }

    private double cariDenda(String kodeTransaksi) {
        for (Pengembalian p : DataStore.getDaftarPengembalian()) {
            if (p.getTransaksi().getKode().equalsIgnoreCase(kodeTransaksi)) {
                return p.getDendaTerlambat() + p.getDendaKerusakan();
            }
        }
        return 0;
    }

    private void terapkanFilter() {
        String keyword = txtCari.getText().toLowerCase().trim();
        String status = cmbStatus.getValue();

        filteredData.setPredicate(trx -> {
            String stTrx = DataStore.sudahDikembalikan(trx.getKode()) ? "Selesai" : "Berjalan";
            boolean cocokStatus = status.equals("Semua") || stTrx.equalsIgnoreCase(status);
            boolean cocokCari = keyword.isEmpty()
                    || trx.getKode().toLowerCase().contains(keyword)
                    || trx.getNamaPelanggan().toLowerCase().contains(keyword);
            return cocokStatus && cocokCari;
        });
        tblLaporan.refresh();
    }

    @FXML
    private void refreshLaporan() {
        double totalSewa = 0;
        for (TransaksiSewa t : TransaksiSewaController.daftarTransaksi) {
            totalSewa += t.getTotalBiaya();
        }

        double totalDenda = 0;
        for (Pengembalian p : DataStore.getDaftarPengembalian()) {
            totalDenda += p.getDendaTerlambat() + p.getDendaKerusakan();
        }

        double totalServis = 0;
        for (CatatanServis cs : DataStore.getDaftarServis()) {
            totalServis += cs.getBiayaServis();
        }

        double labaBersih = (totalSewa + totalDenda) - totalServis;

        lblPendapatanSewa.setText(rupiah.format(totalSewa));
        lblPendapatanDenda.setText(rupiah.format(totalDenda));
        lblBiayaServis.setText(rupiah.format(totalServis));
        lblLabaBersih.setText(rupiah.format(labaBersih));
        terapkanFilter();
    }

    @FXML
    private void handleCetakRekap() {
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Rekapitulasi Keuangan");
        info.setHeaderText("Ringkasan Laporan Berhasil Dibuat");
        info.setContentText(
                "Pendapatan Sewa  : " + lblPendapatanSewa.getText() + "\n" +
                "Pendapatan Denda : " + lblPendapatanDenda.getText() + "\n" +
                "Biaya Servis     : " + lblBiayaServis.getText() + "\n" +
                "--------------------------------\n" +
                "Laba Bersih      : " + lblLabaBersih.getText()
        );
        info.showAndWait();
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
            e.printStackTrace();
        }
    }
}