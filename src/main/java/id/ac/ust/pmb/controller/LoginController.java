package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.model.User;
import id.ac.ust.pmb.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Halaman 4 - Login. */
public class LoginController extends BaseController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;

    private final AuthService authService = new AuthService();

    @Override
    protected void onLoad() {
        txtPassword.setOnAction(e -> login());
    }

    @FXML
    private void login() {
        jalankan(() -> {
            User user = authService.login(teks(txtUsername), txtPassword.getText());
            // POLYMORPHISM: halaman tujuan ditentukan oleh objek (CalonMahasiswa / Admin)
            pindah(user.getDashboardView());
        });
    }

    @FXML private void keRegister() { pindah("register"); }
    @FXML private void kembali() { pindah("landing"); }
}
