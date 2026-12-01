package org.example;

public class LoketServis {
    private final int idLoket;
    private final String namaLoket;
    private final String kategori;
    private TiketAntrean tiketAktif;

    public LoketServis(int idLoket, String namaLoket, String kategori) {
        this.idLoket = idLoket;
        this.namaLoket = namaLoket;
        this.kategori = kategori;
        this.tiketAktif = null;
    }

    public boolean isKosong() {
        return tiketAktif == null;
    }

    public void mulaiLayanan(TiketAntrean tiket) {
        this.tiketAktif = tiket;
        if (this.tiketAktif != null) {
            this.tiketAktif.ubahStatus("DILAYANI");
        }
    }

    public TiketAntrean selesaiLayanan() {
        if (tiketAktif == null) return null;
        TiketAntrean selesai = tiketAktif;
        selesai.ubahStatus("SELESAI");
        tiketAktif = null;
        return selesai;
    }

    public TiketAntrean lewatiLayanan() {
        if (tiketAktif == null) return null;
        TiketAntrean dilewati = tiketAktif;
        dilewati.ubahStatus("DILEWATI");
        tiketAktif = null;
        return dilewati;
    }

    public int getIdLoket() { return idLoket; }
    public String getNamaLoket() { return namaLoket; }
    public String getKategori() { return kategori; }
    public TiketAntrean getTiketAktif() { return tiketAktif; }
}