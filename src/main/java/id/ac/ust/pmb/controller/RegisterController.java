package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.service.AuthService;
import id.ac.ust.pmb.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Halaman 3 - Registrasi Akun. */
public class RegisterController extends BaseController {

    @FXML private TextField txtNama;
    @FXML private TextField txtUsername;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;
    @FXML private PasswordField txtKonfirmasi;

    private final AuthService authService = new AuthService();

    @Override
    protected void onLoad() {
        txtNama.requestFocus();
    }

    @FXML
    private void daftar() {
        jalankan(() -> {
            authService.register(teks(txtNama), teks(txtUsername), teks(txtEmail),
                    txtPassword.getText(), txtKonfirmasi.getText());
            AlertUtil.info("Registrasi Berhasil", "Akun berhasil dibuat. Silakan login.");
            pindah("login");
        });
    }

    @FXML private void keLogin() { pindah("login"); }
    @FXML private void kembali() { pindah("landing"); }
}
