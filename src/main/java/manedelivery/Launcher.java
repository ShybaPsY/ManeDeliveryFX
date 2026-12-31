package manedelivery;

import javafx.application.Application;

/** Existe para o Java abrir o JavaFX sem precisar de parametros de modulo. */
public class Launcher {
    public static void main(String[] args) {
        Application.launch(ManeDeliveryFX.class, args);
    }
}
