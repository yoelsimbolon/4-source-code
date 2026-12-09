package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.service.ValidationException;
import id.ac.ust.pmb.util.AlertUtil;
import id.ac.ust.pmb.util.SceneManager;
import javafx.fxml.FXML;

/**
 * ABSTRACTION + TEMPLATE METHOD: semua controller halaman mewarisi kelas ini.
 * initialize() dipanggil otomatis oleh FXMLLoader, lalu memanggil onLoad()
 * yang diimplementasikan berbeda oleh setiap subclass (POLYMORPHISM).
 */
public abstract class BaseController {

    @FXML
    public final void initialize() {
        jalankan(this::onLoad);
    }

    /** Dipanggil saat halaman dibuka: isi data awal halaman di sini. */
    protected abstract void onLoad();

    /** Menjalankan aksi dengan penanganan error yang seragam. */
    protected void jalankan(Runnable aksi) {
        try {
            aksi.run();
        } catch (ValidationException e) {
            AlertUtil.errors("Periksa Kembali", e.getErrors());
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.error("Terjadi Kesalahan", e.getMessage() == null ? e.toString() : e.getMessage());
        }
    }

    protected void pindah(String halaman) {
        SceneManager.goTo(halaman);
    }

    protected static String teks(javafx.scene.control.TextInputControl c) {
        return c.getText() == null ? "" : c.getText().trim();
    }
}
