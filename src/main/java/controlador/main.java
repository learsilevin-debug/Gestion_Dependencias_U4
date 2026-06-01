package controlador;

import java.util.Locale;

import vista.ventana;

public class main {
    public static void main(String[] args) {

        // ===== Opciones de idioma =====
        Locale lenguaje = new Locale("es"); // Para Español
        // Locale lenguaje = new Locale("en"); // Para Inglés
        // Locale lenguaje = new Locale("de"); // Para Alemán

        ventana v = new ventana(lenguaje);
        v.setVisible(true);
        v.setLocationRelativeTo(null);
    }
}
