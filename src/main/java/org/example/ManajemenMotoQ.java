package org.example;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class ManajemenMotoQ {
    public static final String LAYANAN_SERVIS = "Servis Ringan";
    public static final String LAYANAN_OLI = "Ganti Oli";

    private static final int DURASI_SERVIS = 30; // menit per motor
    private static final int DURASI_OLI = 15;    // menit per motor

    private final Queue<TiketAntrean> queueServis;
    private final Queue<TiketAntrean> queueOli;
    private final List<TiketAntrean> riwayatSelesai;
    private final List<TiketAntrean> daftarDilewati;

    private final LoketServis loketServis;
    private final LoketServis loketOli;

    private int counterSR;
    private int counterGO;

    public ManajemenMotoQ() {
        this.queueServis = new LinkedList<>();
        this.queueOli = new LinkedList<>();
        this.riwayatSelesai = new ArrayList<>();
        this.daftarDilewati = new ArrayList<>();
        this.loketServis = new LoketServis(1, "Loket 1 - Servis Ringan", LAYANAN_SERVIS);
        this.loketOli = new LoketServis(2, "Loket 2 - Ganti Oli", LAYANAN_OLI);
        this.counterSR = 0;
        this.counterGO = 0;
    }

    public boolean cekDuplikatPlat(String platNomor) {
        String target = platNomor.trim().toUpperCase();
        for (TiketAntrean t : queueServis) {
            if (t.getPlatNomor().equals(target)) return true;
        }
        for (TiketAntrean t : queueOli) {
            if (t.getPlatNomor().equals(target)) return true;
        }
        if (!loketServis.isKosong() && loketServis.getTiketAktif().getPlatNomor().equals(target)) {
            return true;
        }
        if (!loketOli.isKosong() && loketOli.getTiketAktif().getPlatNomor().equals(target)) {
            return true;
        }
        return false;
    }

    public int hitungEstimasi(String kategori) {
        if (LAYANAN_SERVIS.equals(kategori)) {
            int sedangDilayani = loketServis.isKosong() ? 0 : 1;
            return (queueServis.size() + sedangDilayani) * DURASI_SERVIS;
        } else {
            int sedangDilayani = loketOli.isKosong() ? 0 : 1;
            return (queueOli.size() + sedangDilayani) * DURASI_OLI;
        }
    }

    public TiketAntrean tambahAntrean(String nama, String platNomor, String kategori) {
        int estimasi = hitungEstimasi(kategori);
        TiketAntrean tiketBaru;

        if (LAYANAN_SERVIS.equals(kategori)) {
            counterSR++;
            String kode = String.format("SR-%03d", counterSR);
            tiketBaru = new TiketAntrean(kode, nama.trim(), platNomor.trim(), LAYANAN_SERVIS, estimasi);
            queueServis.offer(tiketBaru); // Enqueue
        } else {
            counterGO++;
            String kode = String.format("GO-%03d", counterGO);
            tiketBaru = new TiketAntrean(kode, nama.trim(), platNomor.trim(), LAYANAN_OLI, estimasi);
            queueOli.offer(tiketBaru); // Enqueue
        }
        return tiketBaru;
    }

    public TiketAntrean panggilBerikutnya(String kategori) {
        LoketServis loket = LAYANAN_SERVIS.equals(kategori) ? loketServis : loketOli;
        Queue<TiketAntrean> antrean = LAYANAN_SERVIS.equals(kategori) ? queueServis : queueOli;

        if (!loket.isKosong()) {
            throw new IllegalStateException("Selesaikan atau lewati antrean aktif di " + loket.getNamaLoket() + " terlebih dahulu.");
        }
        if (antrean.isEmpty()) {
            return null;
        }

        TiketAntrean berikutnya = antrean.poll(); // Dequeue
        loket.mulaiLayanan(berikutnya);
        return berikutnya;
    }

    public TiketAntrean selesaikanLoket(String kategori) {
        LoketServis loket = LAYANAN_SERVIS.equals(kategori) ? loketServis : loketOli;
        TiketAntrean selesai = loket.selesaiLayanan();
        if (selesai != null) {
            riwayatSelesai.add(selesai);
        }
        return selesai;
    }

    public TiketAntrean lewatiLoket(String kategori) {
        LoketServis loket = LAYANAN_SERVIS.equals(kategori) ? loketServis : loketOli;
        TiketAntrean dilewati = loket.lewatiLayanan();
        if (dilewati != null) {
            daftarDilewati.add(dilewati);
        }
        return dilewati;
    }

    public List<TiketAntrean> getSemuaAntreanMenunggu() {
        List<TiketAntrean> gabungan = new ArrayList<>();
        gabungan.addAll(queueServis);
        gabungan.addAll(queueOli);
        return gabungan;
    }

    public List<TiketAntrean> getSemuaRiwayat() {
        List<TiketAntrean> gabungan = new ArrayList<>();
        gabungan.addAll(riwayatSelesai);
        gabungan.addAll(daftarDilewati);
        return gabungan;
    }

    public void simpanRekapCSV(File fileTujuan) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileTujuan))) {
            writer.write("No_Antrean,Nama_Pelanggan,Plat_Nomor,Jenis_Layanan,Waktu_Daftar,Waktu_Selesai,Status");
            writer.newLine();
            for (TiketAntrean t : getSemuaRiwayat()) {
                writer.write(String.format("%s,\"%s\",%s,%s,%s,%s,%s",
                        t.getNomorAntrean(),
                        t.getNama().replace("\"", "\"\""),
                        t.getPlatNomor(),
                        t.getLayanan(),
                        t.getWaktuDaftar(),
                        t.getWaktuSelesai(),
                        t.getStatus()));
                writer.newLine();
            }
        }
    }

    public LoketServis getLoketServis() { return loketServis; }
    public LoketServis getLoketOli() { return loketOli; }
    public int getTotalMenunggu() { return queueServis.size() + queueOli.size(); }
    public int getTotalDilayani() { return (loketServis.isKosong() ? 0 : 1) + (loketOli.isKosong() ? 0 : 1); }
    public int getTotalSelesai() { return riwayatSelesai.size(); }
    public int getTotalDilewati() { return daftarDilewati.size(); }
}