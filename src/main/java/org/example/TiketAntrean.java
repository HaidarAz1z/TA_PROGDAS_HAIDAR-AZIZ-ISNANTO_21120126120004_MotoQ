package org.example;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class TiketAntrean {
    private final String nomorAntrean;
    private final String nama;
    private final String platNomor;
    private final String layanan;
    private final String waktuDaftar;
    private final int estimasiMenit;
    private String waktuSelesai;
    private String status; // MENUNGGU, DILAYANI, SELESAI, DILEWATI

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public TiketAntrean(String nomorAntrean, String nama, String platNomor, String layanan, int estimasiMenit) {
        this.nomorAntrean = nomorAntrean;
        this.nama = nama;
        this.platNomor = platNomor.toUpperCase();
        this.layanan = layanan;
        this.estimasiMenit = estimasiMenit;
        this.waktuDaftar = LocalTime.now().format(TIME_FMT);
        this.waktuSelesai = "-";
        this.status = "MENUNGGU";
    }

    public void ubahStatus(String statusBaru) {
        this.status = statusBaru;
        if ("SELESAI".equals(statusBaru) || "DILEWATI".equals(statusBaru)) {
            this.waktuSelesai = LocalTime.now().format(TIME_FMT);
        }
    }

    public String formatRingkas() {
        return nomorAntrean + " | " + platNomor + " (" + nama + ")";
    }

    public String getNomorAntrean() { return nomorAntrean; }
    public String getNama() { return nama; }
    public String getPlatNomor() { return platNomor; }
    public String getLayanan() { return layanan; }
    public String getWaktuDaftar() { return waktuDaftar; }
    public int getEstimasiMenit() { return estimasiMenit; }
    public String getEstimasiText() { return getEstimasiMenit() == 0 ? "Berikutnya" : getEstimasiMenit() + " menit"; }
    public String getWaktuSelesai() { return waktuSelesai; }
    public String getStatus() { return status; }
}
