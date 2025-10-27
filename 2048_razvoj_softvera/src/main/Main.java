package main;

import grafika.GUI;

/**
 * Glavna klasa koja pokreće GUI verziju igre 2048.
 * Kreira GUI objekat i prikazuje ga na ekranu.
 */
public class Main {
    /**
     * Ulazna tačka za pokretanje aplikacije.
     * Kreira i prikazuje GUI za igru 2048.
     *
     * @param args Argumenti komandne linije (ne koriste se u ovoj verziji).
     */
    public static void main(String[] args) {
        // Kreira GUI za igru 2048 i postavlja ga kao vidljiv
        GUI gameGUI = new GUI();
        gameGUI.setVisible(true);
    }
}
