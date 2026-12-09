package id.ac.ust.pmb;

import javafx.application.Application;

/**
 * Kelas pembungkus agar aplikasi bisa dijalankan dari VS Code (tombol Run)
 * tanpa module-info.java.
 */
public class Launcher {
    public static void main(String[] args) {
        Application.launch(Main.class, args);
    }
}
