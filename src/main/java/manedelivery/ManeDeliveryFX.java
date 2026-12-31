package manedelivery;

import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import manedelivery.db.util.ErroBanco;
import manedelivery.db.util.SingletonDB;
import manedelivery.util.Aviso;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Locale;
import java.util.function.Consumer;

public class ManeDeliveryFX extends Application {
    @Override
    public void start(Stage stage) {
        Locale.setDefault(Locale.of("pt", "BR"));
        Thread.setDefaultUncaughtExceptionHandler((thread, erro) -> Platform.runLater(() -> Aviso.erro(erro)));
        setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        for (String fonte : new String[]{"Barlow-Regular", "Barlow-Bold", "BarlowCondensed-Bold"})
            Font.loadFont(ManeDeliveryFX.class.getResource("fontes/" + fonte + ".ttf").toExternalForm(), 14);
        try {
            SingletonDB.conectar();
        } catch (ErroBanco e) {
            Aviso.erro(e);
            Platform.exit();
            return;
        }
        Scene scene = new Scene(carregar("principal-view.fxml", c -> { }), 1280, 780);
        scene.getStylesheets().add(ManeDeliveryFX.class.getResource("estilos.css").toExternalForm());
        stage.setTitle("Mané Delivery");
        stage.setMinWidth(1080);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        SingletonDB.fechar();
    }

    /** Abre um fxml e deixa mexer no controller dele antes de aparecer. */
    public static <C> Parent carregar(String fxml, Consumer<C> preparar) {
        try {
            FXMLLoader loader = new FXMLLoader(ManeDeliveryFX.class.getResource(fxml));
            Parent tela = loader.load();
            preparar.accept(loader.getController());
            return tela;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
