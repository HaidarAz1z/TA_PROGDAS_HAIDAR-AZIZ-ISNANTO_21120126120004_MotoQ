package org.example;

import javafx.animation.*;
import javafx.application.Application;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.util.Duration;

import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class MotoQApp extends Application {
    private final ManajemenMotoQ manager = new ManajemenMotoQ();
    private Stage primaryStage;

    // Komponen UI Utama
    private Label lblWaktuRealtime, lblTiketNomor, lblTiketDetail, lblTiketEstimasi, lblRingkasanStatus;
    private TextField txtNama, txtPlat;
    private RadioButton rbServis, rbOli;
    private KartuLoket kartuSR, kartuGO;

    private final ObservableList<TiketAntrean> dataMenunggu = FXCollections.observableArrayList();
    private final ObservableList<TiketAntrean> dataRiwayat = FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        VBox panelKiri = buatPanelKiri();
        panelKiri.setPrefWidth(335);
        panelKiri.setMinWidth(305);

        VBox panelKanan = buatPanelKanan();
        HBox.setHgrow(panelKanan, Priority.ALWAYS);

        HBox tengahBox = new HBox(14, panelKiri, panelKanan);
        tengahBox.setPadding(new Insets(14));

        BorderPane root = new BorderPane(tengahBox, buatPanelHeader(), null, buatPanelFooter(), null);
        root.setStyle("-fx-background-color: #E2E8F0; -fx-font-family: 'Segoe UI', 'SansSerif';");

        stage.setTitle("MotoQ — Manajemen Antrean Loket Bengkel Motor Harian");
        stage.setScene(new Scene(root, 1140, 700));
        stage.setMinWidth(980);
        stage.setMinHeight(630);
        stage.show();

        mulaiJamRealtime();
        refreshTampilan();
    }

    private HBox buatPanelHeader() {
        Label lblJudul = buatLabel("MotoQ — Sistem Antrean Loket Bengkel Motor Harian", 19, true, "#FFFFFF");
        Label lblSub = buatLabel("Pengelolaan Jalur Servis Ringan & Ganti Oli", 12.5, true, "#F1F5F9");

        lblWaktuRealtime = new Label();
        lblWaktuRealtime.setTextFill(Color.web("#FEF08A"));
        lblWaktuRealtime.setFont(Font.font("Monospaced", FontWeight.BOLD, 14));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(new VBox(3, lblJudul, lblSub), spacer, lblWaktuRealtime);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 20, 15, 20));
        header.setStyle("-fx-background-color: #0F294A; -fx-border-color: #09192E; -fx-border-width: 0 0 2 0;");
        return header;
    }

    private VBox buatPanelKiri() {
        txtNama = buatInput("Contoh: Budi Santoso");
        txtPlat = buatInput("Contoh: H 1234 AB");

        ToggleGroup group = new ToggleGroup();
        rbServis = buatRadio("Servis Ringan (~30 menit)", group, true);
        rbOli = buatRadio("Ganti Oli (~15 menit)", group, false);

        Button btnAmbil = buatTombol("Ambil Nomor Antrean", "#0F294A", "#FFFFFF", "#09192E", 40);
        btnAmbil.setMaxWidth(Double.MAX_VALUE);
        btnAmbil.setOnAction(e -> aksiAmbilNomor());

        VBox cardForm = new VBox(10,
                buatLabel("Ambil Nomor Antrean", 16, true, "#0F294A"), new Separator(),
                buatLabel("Nama Pelanggan:", 12.5, true, "#0F172A"), txtNama,
                buatLabel("Nomor Pelat Kendaraan:", 12.5, true, "#0F172A"), txtPlat,
                buatLabel("Jenis Layanan:", 12.5, true, "#0F172A"), new VBox(8, rbServis, rbOli),
                btnAmbil
        );
        cardForm.setPadding(new Insets(16));
        cardForm.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8; -fx-border-color: #94A3B8; -fx-border-width: 1.5; -fx-border-radius: 8;");

        lblTiketNomor = buatLabel("---", 36, true, "#0F172A");
        lblTiketDetail = buatLabel("Belum ada tiket diterbitkan", 12.5, true, "#1E293B");
        lblTiketDetail.setWrapText(true);
        lblTiketDetail.setAlignment(Pos.CENTER);
        lblTiketEstimasi = buatLabel("Estimasi tunggu: -", 12.5, true, "#065F46");

        VBox cardTiket = new VBox(7, buatLabel("NOMOR ANTREAN TERAKHIR", 12, true, "#1E3A8A"), lblTiketNomor, lblTiketDetail, lblTiketEstimasi);
        cardTiket.setAlignment(Pos.CENTER);
        cardTiket.setPadding(new Insets(18, 14, 18, 14));
        cardTiket.setStyle("-fx-background-color: #DBEAFE; -fx-background-radius: 8; -fx-border-color: #2563EB; -fx-border-width: 1.5; -fx-border-radius: 8;");
        VBox.setVgrow(cardTiket, Priority.ALWAYS);

        return new VBox(14, cardForm, cardTiket);
    }

    private VBox buatPanelKanan() {
        kartuSR = new KartuLoket("Loket 1 — Servis Ringan", ManajemenMotoQ.LAYANAN_SERVIS);
        kartuGO = new KartuLoket("Loket 2 — Ganti Oli", ManajemenMotoQ.LAYANAN_OLI);
        HBox.setHgrow(kartuSR.root, Priority.ALWAYS);
        HBox.setHgrow(kartuGO.root, Priority.ALWAYS);

        TabPane tabPane = new TabPane(
                new Tab("Antrean Menunggu", buatTabel(dataMenunggu, "Tidak ada kendaraan dalam antrean menunggu", new String[][]{
                        {"No. Antrean", "nomorAntrean"}, {"Nama Pelanggan", "nama"}, {"Plat Motor", "platNomor"},
                        {"Layanan", "layanan"}, {"Waktu Daftar", "waktuDaftar"}, {"Estimasi Tunggu", "estimasiText"}
                })),
                new Tab("Riwayat Selesai & Dilewati", buatTabel(dataRiwayat, "Belum ada riwayat layanan hari ini", new String[][]{
                        {"No. Antrean", "nomorAntrean"}, {"Nama Pelanggan", "nama"}, {"Plat Motor", "platNomor"},
                        {"Layanan", "layanan"}, {"Waktu Daftar", "waktuDaftar"}, {"Waktu Selesai", "waktuSelesai"}, {"Status", "status"}
                }))
        );
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #94A3B8; -fx-border-width: 1.5; -fx-border-radius: 6; -fx-background-radius: 6;");
        tabPane.getTabs().forEach(t -> t.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;"));
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        return new VBox(14, new HBox(14, kartuSR.root, kartuGO.root), tabPane);
    }

    private HBox buatPanelFooter() {
        lblRingkasanStatus = buatLabel("", 13, true, "#0F172A");
        Button btnEkspor = buatTombol("Ekspor Rekap Harian (.CSV)", "#E2E8F0", "#0F172A", "#475569", 32);
        btnEkspor.setOnAction(e -> aksiEksporCSV());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox footer = new HBox(lblRingkasanStatus, spacer, btnEkspor);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(11, 20, 11, 20));
        footer.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #94A3B8; -fx-border-width: 1.5 0 0 0;");
        return footer;
    }

    // --- HELPER PEMBUAT KOMPONEN UI ---

    private Label buatLabel(String teks, double size, boolean bold, String hexColor) {
        Label lbl = new Label(teks);
        lbl.setFont(Font.font("SansSerif", bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        lbl.setTextFill(Color.web(hexColor));
        return lbl;
    }

    private TextField buatInput(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setPrefHeight(36);
        tf.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #0F172A; -fx-prompt-text-fill: #475569; " +
                "-fx-border-color: #64748B; -fx-border-width: 1.5; -fx-border-radius: 5; -fx-background-radius: 5; -fx-font-size: 13px;");
        return tf;
    }

    private RadioButton buatRadio(String teks, ToggleGroup group, boolean selected) {
        RadioButton rb = new RadioButton(teks);
        rb.setToggleGroup(group);
        rb.setSelected(selected);
        rb.setStyle("-fx-text-fill: #0F172A; -fx-font-size: 13px; -fx-font-weight: bold;");
        return rb;
    }

    private Button buatTombol(String teks, String bg, String fg, String border, double height) {
        Button btn = new Button(teks);
        btn.setPrefHeight(height);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle(String.format("-fx-background-color: %s; -fx-text-fill: %s; -fx-border-color: %s; " +
                "-fx-border-width: 1.5; -fx-font-weight: bold; -fx-font-size: 12.5px; -fx-background-radius: 5; -fx-border-radius: 5; -fx-cursor: hand;", bg, fg, border));
        return btn;
    }

    private TableView<TiketAntrean> buatTabel(ObservableList<TiketAntrean> items, String kosongMsg, String[][] kolomConfig) {
        TableView<TiketAntrean> tabel = new TableView<>(items);
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabel.setStyle("-fx-font-size: 13px; -fx-selection-bar: #DBEAFE; -fx-selection-bar-text: #0F172A;");
        tabel.setPlaceholder(buatLabel(kosongMsg, 13, true, "#334155"));

        for (String[] k : kolomConfig) {
            TableColumn<TiketAntrean, String> col = new TableColumn<>(k[0]);
            col.setCellValueFactory(new PropertyValueFactory<>(k[1]));
            tabel.getColumns().add(col);
        }

        tabel.skinProperty().addListener((obs, o, n) -> {
            if (n != null) {
                tabel.lookupAll(".column-header").forEach(node -> node.setStyle("-fx-background-color: #0F294A; -fx-border-color: #334155; -fx-border-width: 0 1 1 0;"));
                tabel.lookupAll(".column-header .label").forEach(node -> node.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 12.5px;"));
            }
        });
        return tabel;
    }

    private void mulaiJamRealtime() {
        DateTimeFormatter fmtTgl = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.forLanguageTag("id-ID"));
        DateTimeFormatter fmtJam = DateTimeFormatter.ofPattern("HH:mm:ss");
        Timeline clock = new Timeline(new KeyFrame(Duration.ZERO, e ->
                lblWaktuRealtime.setText(LocalDate.now().format(fmtTgl) + "  |  " + LocalTime.now().format(fmtJam) + " WIB")),
                new KeyFrame(Duration.seconds(1)));
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();
    }

    // --- EVENT HANDLERS ---

    private void aksiAmbilNomor() {
        String nama = txtNama.getText().trim(), plat = txtPlat.getText().trim();
        String kategori = rbServis.isSelected() ? ManajemenMotoQ.LAYANAN_SERVIS : ManajemenMotoQ.LAYANAN_OLI;

        if (nama.isEmpty() || plat.isEmpty()) {
            dialog(Alert.AlertType.WARNING, "Validasi Input", "Nama pelanggan dan nomor pelat motor wajib diisi!");
            return;
        }
        if (manager.cekDuplikatPlat(plat)) {
            dialog(Alert.AlertType.WARNING, "Pelat Duplikat", "Kendaraan pelat " + plat.toUpperCase() + " masih dalam antrean aktif.");
            return;
        }

        TiketAntrean t = manager.tambahAntrean(nama, plat, kategori);
        lblTiketNomor.setText(t.getNomorAntrean());
        lblTiketDetail.setText(t.getPlatNomor() + " — " + t.getNama() + " (" + t.getLayanan() + ")");
        lblTiketEstimasi.setText(t.getEstimasiMenit() == 0 ? "Estimasi tunggu: Langsung dilayani" : "Estimasi tunggu: ± " + t.getEstimasiMenit() + " menit");

        txtNama.clear();
        txtPlat.clear();
        txtNama.requestFocus();
        refreshTampilan();
    }

    private void aksiPanggil(String kategori) {
        try {
            TiketAntrean t = manager.panggilBerikutnya(kategori);
            if (t == null) {
                dialog(Alert.AlertType.INFORMATION, "Antrean Kosong", "Belum ada antrean menunggu untuk " + kategori + ".");
                return;
            }
            refreshTampilan();
            String loket = ManajemenMotoQ.LAYANAN_SERVIS.equals(kategori) ? "Loket 1" : "Loket 2";
            dialog(Alert.AlertType.INFORMATION, "Panggilan Antrean",
                    String.format("Memanggil Nomor: %s\nPelat: %s\nPelanggan: %s\nSilakan menuju %s.", t.getNomorAntrean(), t.getPlatNomor(), t.getNama(), loket));
        } catch (IllegalStateException ex) {
            dialog(Alert.AlertType.WARNING, "Loket Masih Sibuk", ex.getMessage());
        }
    }

    private void aksiPanggilUlang(String kategori) {
        LoketServis loket = ManajemenMotoQ.LAYANAN_SERVIS.equals(kategori) ? manager.getLoketServis() : manager.getLoketOli();
        if (!loket.isKosong()) {
            TiketAntrean t = loket.getTiketAktif();
            dialog(Alert.AlertType.INFORMATION, "Panggil Ulang",
                    String.format("PANGGILAN ULANG — Nomor: %s\nPelat: %s (%s)\nHarap segera menuju %s.", t.getNomorAntrean(), t.getPlatNomor(), t.getNama(), loket.getNamaLoket()));
        }
    }

    private void aksiLewati(String kategori) {
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION, "Tandai antrean aktif ini sebagai DILEWATI?");
        konfirmasi.setTitle("Konfirmasi Lewati");
        konfirmasi.setHeaderText(null);
        konfirmasi.showAndWait().filter(r -> r == ButtonType.OK).ifPresent(r -> {
            manager.lewatiLoket(kategori);
            refreshTampilan();
        });
    }

    private void aksiEksporCSV() {
        if (manager.getSemuaRiwayat().isEmpty()) {
            dialog(Alert.AlertType.INFORMATION, "Data Kosong", "Belum ada data riwayat untuk diekspor.");
            return;
        }
        FileChooser fc = new FileChooser();
        fc.setTitle("Simpan Rekap Harian MotoQ");
        fc.setInitialFileName("Rekap_MotoQ_" + LocalDate.now() + ".csv");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));

        File file = fc.showSaveDialog(primaryStage);
        if (file != null) {
            try {
                manager.simpanRekapCSV(file);
                dialog(Alert.AlertType.INFORMATION, "Ekspor Berhasil", "Rekap disimpan ke:\n" + file.getAbsolutePath());
            } catch (IOException ex) {
                dialog(Alert.AlertType.ERROR, "Error Ekspor", "Gagal menyimpan file: " + ex.getMessage());
            }
        }
    }

    private void dialog(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe, pesan);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void refreshTampilan() {
        kartuSR.update(manager.getLoketServis());
        kartuGO.update(manager.getLoketOli());
        dataMenunggu.setAll(manager.getSemuaAntreanMenunggu());
        dataRiwayat.setAll(manager.getSemuaRiwayat());
        lblRingkasanStatus.setText(String.format(
                "Status Harian:   Menunggu: %d   |   Sedang Dilayani: %d   |   Selesai: %d   |   Dilewati: %d",
                manager.getTotalMenunggu(), manager.getTotalDilayani(), manager.getTotalSelesai(), manager.getTotalDilewati()));
    }

    // --- INNER CLASS UNTUK KARTU LOKET (MENGHILANGKAN DUPLIKASI LOKET 1 & 2) ---
    private class KartuLoket {
        final VBox root = new VBox(10);
        final VBox infoBox = new VBox(4);
        final Label lblNomor = buatLabel("KOSONG", 30, true, "#475569");
        final Label lblDetail = buatLabel("Siap memanggil antrean berikutnya", 12.5, true, "#1E293B");
        final Button btnPanggil = buatTombol("Panggil Berikutnya", "#047857", "#FFFFFF", "#065F46", 34);
        final Button btnSelesai = buatTombol("Selesai", "#1D4ED8", "#FFFFFF", "#1E3A8A", 34);
        final Button btnUlang = buatTombol("Panggil Ulang", "#F1F5F9", "#0F172A", "#64748B", 34);
        final Button btnLewati = buatTombol("Lewati", "#B91C1C", "#FFFFFF", "#7F1D1D", 34);

        KartuLoket(String judul, String kategori) {
            infoBox.setAlignment(Pos.CENTER);
            infoBox.setPadding(new Insets(10, 8, 10, 8));
            infoBox.getChildren().addAll(lblNomor, lblDetail);

            btnPanggil.setOnAction(e -> aksiPanggil(kategori));
            btnSelesai.setOnAction(e -> { if (manager.selesaikanLoket(kategori) != null) refreshTampilan(); });
            btnUlang.setOnAction(e -> aksiPanggilUlang(kategori));
            btnLewati.setOnAction(e -> aksiLewati(kategori));

            GridPane grid = new GridPane();
            grid.setHgap(8);
            grid.setVgap(8);
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(50);
            grid.getColumnConstraints().addAll(col, col);
            grid.addRow(0, btnPanggil, btnSelesai);
            grid.addRow(1, btnUlang, btnLewati);

            root.setPadding(new Insets(14));
            root.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8; -fx-border-color: #94A3B8; -fx-border-width: 1.5; -fx-border-radius: 8;");
            root.getChildren().addAll(buatLabel(judul, 15, true, "#0F172A"), new Separator(), infoBox, grid);
        }

        void update(LoketServis loket) {
            boolean kosong = loket.isKosong();
            lblNomor.setText(kosong ? "KOSONG" : loket.getTiketAktif().getNomorAntrean());
            lblNomor.setTextFill(Color.web(kosong ? "#475569" : "#0F294A"));
            lblDetail.setText(kosong ? "Siap memanggil antrean berikutnya" : loket.getTiketAktif().getPlatNomor() + " — " + loket.getTiketAktif().getNama());
            infoBox.setStyle(kosong
                    ? "-fx-background-color: #F1F5F9; -fx-background-radius: 6; -fx-border-color: #94A3B8; -fx-border-radius: 6;"
                    : "-fx-background-color: #FEF3C7; -fx-background-radius: 6; -fx-border-color: #D97706; -fx-border-width: 1.5; -fx-border-radius: 6;");

            setAktif(btnPanggil, kosong);
            setAktif(btnSelesai, !kosong);
            setAktif(btnUlang, !kosong);
            setAktif(btnLewati, !kosong);
        }

        private void setAktif(Button btn, boolean aktif) {
            btn.setDisable(!aktif);
            btn.setOpacity(aktif ? 1.0 : 0.45);
        }
    }
}