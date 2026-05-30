package Utils;

import Models.Achat;
import Models.Client;
import Models.Voiture;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class FactureGenerator {
    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
    private static final Font NORMAL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.BLACK);
    private static final Font BOLD_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.BLACK);

    public static void generate(Achat achat, Client client, Voiture voiture, String filePath) {
        Document document = new Document();
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(filePath);
            PdfWriter.getInstance(document, fos);
            document.open();

            addHeader(document, achat);
            addClientInfo(document, client);
            addProductTable(document, achat, voiture);
            addFooter(document, achat, voiture);

        } catch (DocumentException | IOException e) {
            throw new RuntimeException("Erreur lors de la génération du PDF: " + e.getMessage(), e);
        } finally {
            if (document != null && document.isOpen()) {
                document.close();
            }
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    System.err.println("Erreur lors de la fermeture du flux: " + e.getMessage());
                }
            }
        }
    }

    private static void addHeader(Document document, Achat achat) throws DocumentException {
        Paragraph title = new Paragraph("Facture N°" + achat.getNumachat(), TITLE_FONT);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20f);
        document.add(title);

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy");
        Paragraph date = new Paragraph("Date de facturation : " + dateFormat.format(achat.getDate()), NORMAL_FONT);
        date.setSpacingAfter(15f);
        document.add(date);
    }

    private static void addClientInfo(Document document, Client client) throws DocumentException {
        Paragraph clientInfo = new Paragraph();
        clientInfo.setFont(NORMAL_FONT);
        clientInfo.add(new Chunk("Nom du Client : ", BOLD_FONT));
        clientInfo.add(client.getNom() + "\n");

        clientInfo.add(new Chunk("Email : ", BOLD_FONT));
        clientInfo.add(client.getMail() != null ? client.getMail() : "Non renseigné");
        clientInfo.add("\n");

        // Ajout du téléphone ici
        clientInfo.add(new Chunk("Téléphone : ", BOLD_FONT));
        clientInfo.add(client.getTelephone() != null ? client.getTelephone() : "Non renseigné");

        clientInfo.setSpacingAfter(20f);
        document.add(clientInfo);
    }

    private static void addProductTable(Document document, Achat achat, Voiture voiture) throws DocumentException {
        if (voiture == null) {
            throw new DocumentException("La voiture est null");
        }

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setSpacingBefore(20f);
        table.setSpacingAfter(30f);

        addTableHeader(table, "Désignation");
        addTableHeader(table, "Quantité");
        addTableHeader(table, "Prix Unitaire");
        addTableHeader(table, "Total");

        addProductRow(table,
                voiture.getDesign(),
                String.valueOf(achat.getQte()),
                formatPrice(voiture.getPrix()),
                formatPrice(voiture.getPrix() * achat.getQte()));

        document.add(table);
    }

    private static void addFooter(Document document, Achat achat, Voiture voiture) throws DocumentException {
        PdfPTable totalTable = new PdfPTable(4);
        totalTable.setWidthPercentage(100);

        totalTable.addCell(createEmptyCell());
        totalTable.addCell(createEmptyCell());
        totalTable.addCell(createEmptyCell());

        PdfPCell totalCell = new PdfPCell(new Phrase(formatPrice(voiture.getPrix() * achat.getQte()), BOLD_FONT));
        totalCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        totalCell.setBorder(Rectangle.TOP);
        totalTable.addCell(totalCell);

        document.add(totalTable);

        Paragraph mention = new Paragraph(
                "\nArrêté par la présente facture à la somme de " +
                        NumberToWords.convert(voiture.getPrix() * achat.getQte()) + " ariary.",
                NORMAL_FONT
        );
        mention.setSpacingBefore(15f);
        document.add(mention);
    }

    private static PdfPCell createEmptyCell() {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        return cell;
    }

    private static void addTableHeader(PdfPTable table, String header) {
        PdfPCell cell = new PdfPCell(new Phrase(header, BOLD_FONT));
        cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5f);
        table.addCell(cell);
    }

    private static void addProductRow(PdfPTable table, String... cells) {
        for (String cell : cells) {
            table.addCell(new Phrase(cell, NORMAL_FONT));
        }
    }

    private static String formatPrice(int price) {
        return String.format("%,d Ar", price);
    }
}