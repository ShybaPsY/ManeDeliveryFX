package manedelivery.reports;

import manedelivery.db.entidades.Pedido;
import manedelivery.db.entidades.Produto;
import manedelivery.util.Texto;
import org.openpdf.text.*;
import org.openpdf.text.Font;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

/** Os tres PDFs do sistema: comprovante de um pedido, pedidos do periodo e lista de precos. */
public class Relatorios {
    private static final Color VERDE = new Color(0x0F, 0x4D, 0x37);
    private static final Color LINHA = new Color(0xC9, 0xD6, 0xCF);
    private static final Font TITULO = fonte("BarlowCondensed-Bold", 26, VERDE);
    private static final Font SUBTITULO = fonte("BarlowCondensed-Bold", 16, VERDE);
    private static final Font NORMAL = fonte("Barlow-Regular", 10, Color.BLACK);
    private static final Font FORTE = fonte("Barlow-Bold", 10, Color.BLACK);

    private Relatorios() {
    }

    public static void pedido(Pedido p, OutputStream saida) {
        documento(PageSize.A5, saida, doc -> {
            doc.add(new Paragraph("Pedido " + p.id(), TITULO));
            doc.add(espaco(new Paragraph("Mané Delivery, " + Texto.data(p.data()), NORMAL)));
            doc.add(new Paragraph(p.cliente() + ", " + p.fone(), FORTE));
            doc.add(espaco(new Paragraph(p.local() + ", " + p.numero() + "\nCEP " + p.cep(), NORMAL)));
            PdfPTable tabela = tabela(new float[]{1, 6, 2.2f, 2.2f}, "Qtd", "Produto", ">Preço", ">Valor");
            for (Pedido.Item item : p.itens())
                linha(tabela, "" + item.quantidade(), item.produto().toString(), ">" + Texto.dinheiro(item.preco()), ">" + Texto.dinheiro(item.valor()));
            doc.add(tabela);
            Paragraph total = new Paragraph("Total " + Texto.dinheiro(p.total()), SUBTITULO);
            total.setAlignment(Element.ALIGN_RIGHT);
            doc.add(total);
            Paragraph pagamento = new Paragraph("Pagamento: " + p.pagamento(), NORMAL);
            pagamento.setAlignment(Element.ALIGN_RIGHT);
            doc.add(pagamento);
        });
    }

    public static void periodo(LocalDate inicio, LocalDate fim, List<Pedido> pedidos, OutputStream saida) {
        documento(PageSize.A4, saida, doc -> {
            doc.add(new Paragraph("Pedidos de " + Texto.data(inicio) + " a " + Texto.data(fim), TITULO));
            doc.add(espaco(new Paragraph(Resumo.de(pedidos).texto(), NORMAL)));
            PdfPTable tabela = tabela(new float[]{1, 2, 4, 3, 2.4f, 2.2f}, "Nº", "Data", "Cliente", "Pagamento", "Entregue", ">Total");
            for (Pedido p : pedidos)
                linha(tabela, "" + p.id(), Texto.data(p.data()), p.cliente(), p.pagamento().nome(), p.entregue() ? "Sim" : "Não", ">" + Texto.dinheiro(p.total()));
            doc.add(tabela);
        });
    }

    /** Os produtos ja chegam em ordem de categoria. */
    public static void precos(List<Produto> produtos, OutputStream saida) {
        documento(PageSize.A4, saida, doc -> {
            doc.add(new Paragraph("Lista de preços", TITULO));
            doc.add(espaco(new Paragraph("Mané Delivery, " + Texto.data(LocalDate.now()), NORMAL)));
            PdfPTable tabela = null;
            int categoria = -1;
            for (Produto p : produtos) {
                if (p.categoria().id() != categoria) {
                    if (tabela != null)
                        doc.add(tabela);
                    categoria = p.categoria().id();
                    doc.add(new Paragraph(p.categoria().nome(), SUBTITULO));
                    tabela = tabela(new float[]{5, 3, 2, 2}, "Produto", "Marca", "Volume", ">Preço");
                }
                linha(tabela, p.nome(), p.marca().nome(), p.volumeTexto(), ">" + Texto.dinheiro(p.preco()));
            }
            doc.add(tabela != null ? tabela : new Paragraph("Nenhum produto cadastrado", NORMAL));
        });
    }

    private static void documento(Rectangle papel, OutputStream saida, Consumer<Document> conteudo) {
        Document doc = new Document(papel, 40, 40, 36, 36);
        PdfWriter.getInstance(doc, saida);
        doc.open();
        conteudo.accept(doc);
        doc.close();
    }

    private static Paragraph espaco(Paragraph paragrafo) {
        paragrafo.setSpacingAfter(12);
        return paragrafo;
    }

    private static PdfPTable tabela(float[] larguras, String... titulos) {
        PdfPTable tabela = new PdfPTable(larguras);
        tabela.setWidthPercentage(100);
        tabela.setSpacingBefore(6);
        tabela.setSpacingAfter(10);
        tabela.setHeaderRows(1);
        for (String titulo : titulos)
            tabela.addCell(celula(titulo, FORTE, VERDE));
        return tabela;
    }

    private static void linha(PdfPTable tabela, String... textos) {
        for (String texto : textos)
            tabela.addCell(celula(texto, NORMAL, LINHA));
    }

    /** Texto que comeca com > fica encostado na direita. */
    private static PdfPCell celula(String texto, Font fonte, Color borda) {
        boolean direita = texto.startsWith(">");
        PdfPCell celula = new PdfPCell(new Phrase(direita ? texto.substring(1) : texto, fonte));
        celula.setHorizontalAlignment(direita ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
        celula.setBorder(Rectangle.BOTTOM);
        celula.setBorderColor(borda);
        celula.setPadding(5);
        return celula;
    }

    private static Font fonte(String nome, float tamanho, Color cor) {
        try (InputStream entrada = Relatorios.class.getResourceAsStream("/manedelivery/fontes/" + nome + ".ttf")) {
            BaseFont base = BaseFont.createFont(nome + ".ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, entrada.readAllBytes(), null);
            return new Font(base, tamanho, Font.NORMAL, cor);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
