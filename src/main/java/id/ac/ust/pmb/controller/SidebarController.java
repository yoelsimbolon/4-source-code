package id.ac.ust.pmb.controller;

import id.ac.ust.pmb.model.User;
import id.ac.ust.pmb.service.AuthService;
import id.ac.ust.pmb.service.Session;
import id.ac.ust.pmb.util.AlertUtil;
import id.ac.ust.pmb.util.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Controller menu samping (dipakai halaman calon mahasiswa & admin). */
public class SidebarController extends BaseController {

    @FXML private VBox root;
    @FXML private Label lblNama;
    @FXML private Label lblRole;

    @Override
    protected void onLoad() {
        User u = Session.get().getUser();
        if (u != null) {
            lblNama.setText(u.getNamaTampilan());
            lblRole.setText(u.getRoleLabel());       // polymorphism
        }
        String aktif = SceneManager.getCurrentPage();
        if ("adm_detail".equals(aktif)) aktif = "adm_pendaftar";
        for (Node n : root.getChildren()) {
            if (n instanceof Button b && aktif != null && aktif.equals(b.getUserData())) {
                b.getStyleClass().add("active");
            }
        }
    }

    @FXML
    private void navigasi(ActionEvent e) {
        Object tujuan = ((Button) e.getSource()).getUserData();
        if (tujuan != null) pindah(tujuan.toString());
    }

    @FXML
    private void logout() {
        if (AlertUtil.confirm("Keluar", "Yakin ingin keluar dari aplikasi?")) {
            new AuthService().logout();
            pindah("login");
        }
    }
}
