package manedelivery.util;

import javafx.application.Platform;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.awt.Desktop;
import java.io.*;
import java.nio.file.Files;

public final class Arquivos {
    public interface Escrita {
        void escrever(OutputStream saida) throws IOException;
    }

    private Arquivos() {
    }

    /** Pergunta onde salvar, grava e abre o arquivo no leitor de PDF do computador. */
    public static void salvarPdf(Window janela, String nome, Escrita escrita) {
        FileChooser escolha = new FileChooser();
        escolha.setTitle("Salvar PDF");
        escolha.setInitialFileName(nome + ".pdf");
        escolha.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
        File arquivo = escolha.showSaveDialog(janela);
        if (arquivo == null)
            return;
        try (OutputStream saida = Files.newOutputStream(arquivo.toPath())) {
            escrita.escrever(saida);
        } catch (IOException e) {
            Aviso.erro(e);
            return;
        }
        // fora da tela principal, porque em alguns Linux o Desktop trava a janela enquanto abre o leitor
        Thread abrir = new Thread(() -> {
            try {
                Desktop.getDesktop().open(arquivo);
            } catch (IOException | UnsupportedOperationException e) {
                Platform.runLater(() -> Aviso.mostrar("PDF salvo", arquivo.getPath()));
            }
        });
        abrir.setDaemon(true);
        abrir.start();
    }
}
