
// package com.gautam.bank.util.pdf;

// import java.io.ByteArrayOutputStream;
// import java.math.BigDecimal;
// import java.util.List;

// import javax.print.attribute.standard.PageRanges;

// import org.springframework.stereotype.Component;

// import com.gautam.bank.dto.response.statement.StatementResponse;
// import com.lowagie.text.Document;
// import com.lowagie.text.Font;
// import com.lowagie.text.FontFactory;
// import com.lowagie.text.Paragraph;
// import com.lowagie.text.pdf.PdfPTable;
// import com.lowagie.text.pdf.PdfWriter;

// @Component
// public class StatementPdfGenerator {

//     public byte[] generatePdf(String customerName, String accountNumber, String period,
//             List<StatementResponse> statements) {

//         ByteArrayOutputStream output = new ByteArrayOutputStream();

//         try {

//             Document document = new Document();

//             PdfWriter.getInstance(document, output);

//             document.open();

//             Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
//             Paragraph title = new Paragraph("GAUTAM DIGITAL BANK", titleFont);
//             title.setAlignment(Paragraph.ALIGN_CENTER);
//             document.add(title);

//             Paragraph heading = new Paragraph("Account STATEMENT");
//             heading.setAlignment(Paragraph.ALIGN_CENTER);
//             document.add(heading);
//             document.add(new Paragraph(""));

//             document.add(new Paragraph("Customer : " + customerName));
//             document.add(new Paragraph("Account Number : " + accountNumber));
//             document.add(new Paragraph("Statement Period : " + period));
//             document.add(new Paragraph(" "));

//             PdfPTable table = new PdfPTable(5);

//             table.setWidthPercentage(100);

//             table.addCell("Txn No");

//             table.addCell("Type");

//             table.addCell("Amount");

//             table.addCell("Balance");

//             table.addCell("Date");

//             for (StatementResponse statement : statements) {
//                 table.addCell(statement.getTransactionNumber());
//                 table.addCell(statement.getTransactionType().name());
//                 table.addCell(statement.getAmount().toString());
//                 table.addCell(statement.getCurrentBalance().toString());
//                 table.addCell(statement.getTransactionDate().toString());
//             }

//             document.add(table);

//             BigDecimal totalCredit = BigDecimal.ZERO;
//             BigDecimal totalDebit = BigDecimal.ZERO;
//             for (StatementResponse statement : statements) {
//                 switch (statement.getTransactionType()) {

//                     case DEPOSIT:
//                         totalCredit = totalCredit.add(statement.getAmount());
//                         break;

//                     case WITHDRAW:
//                     case TRANSFER:
//                         totalDebit = totalDebit.add(statement.getAmount());
//                         break;

//                     default:
//                         break;
//                 }
//             }

//             document.add(new Paragraph(" "));
//             document.add(new Paragraph("Total Credit : " + totalCredit));
//             document.add(new Paragraph("Total Debit : " + totalDebit));

//             if (!statements.isEmpty()) {
//                 document.add(new Paragraph("Closing Balance : " + statements.getLast().getCurrentBalance()));
//             }

//             document.close();

//         } catch (Exception e) {
//             throw new RuntimeException("Error generating PDF", e);
//         }

//         System.out.println("PDF Size : " + output.size());

//         return output.toByteArray();
//     }
// }

package com.gautam.bank.util.pdf;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Component;

import com.gautam.bank.dto.response.statement.StatementResponse;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfShading;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;

@Component
public class StatementPdfGenerator {

    private static final Color NAVY = new Color(27, 35, 64);
    private static final Color PURPLE = new Color(91, 61, 245);
    private static final Color GREY = new Color(110, 119, 135);
    private static final Color LIGHT = new Color(243, 241, 255);
    private static final Color LINE = new Color(228, 224, 250);
    private static final Color INDIGO = new Color(30, 18, 96);
    private static final Color GREEN = new Color(21, 128, 61);
    private static final Color RED = new Color(185, 28, 28);

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH);

    public byte[] generatePdf(String customerName, String accountNumber, String period,
            List<StatementResponse> statements) {

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            Document document = new Document(PageSize.A4, 36, 36, 36, 54);
            PdfWriter writer = PdfWriter.getInstance(document, output);
            writer.setPageEvent(new Footer());
            document.open();

            BigDecimal credit = BigDecimal.ZERO;
            BigDecimal debit = BigDecimal.ZERO;
            for (StatementResponse s : statements) {
                switch (s.getTransactionType().name()) {
                    case "DEPOSIT" -> credit = credit.add(s.getAmount());
                    case "WITHDRAW", "TRANSFER", "LOAN_REPAYMENT" -> debit = debit.add(s.getAmount());
                    default -> {
                    }
                }
            }

            // Latest transaction by date, whatever order the list is in
            BigDecimal closing = statements.stream()
                    .max(Comparator.comparing(StatementResponse::getTransactionDate))
                    .map(StatementResponse::getCurrentBalance)
                    .orElse(BigDecimal.ZERO);

            document.add(header());
            document.add(customerDetails(customerName, accountNumber, period));
            document.add(summary(credit, debit, closing));
            document.add(transactions(statements));

            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF", e);
        }

        return output.toByteArray();
    }

    private PdfPTable header() throws Exception {
        PdfPTable table = fullWidth(2);
        table.setWidths(new float[] { 2, 1 });
        PdfPCell bank = cell("GAUTAM DIGITAL BANK", font(20, true, Color.WHITE), null, Element.ALIGN_LEFT);
        PdfPCell title = cell("ACCOUNT STATEMENT", font(10, true, Color.WHITE), null, Element.ALIGN_RIGHT);
        for (PdfPCell c : new PdfPCell[] { bank, title }) {
            c.setPadding(20);
            table.addCell(c);
        }
        table.setTableEvent((t, widths, heights, headerRows, rowStart, canvases) -> {
            float left = widths[0][0];
            float right = widths[0][widths[0].length - 1];
            float top = heights[0];
            float bottom = heights[heights.length - 1];
            PdfContentByte canvas = canvases[PdfPTable.BASECANVAS];
            canvas.saveState();
            canvas.roundRectangle(left, bottom, right - left, top - bottom, 14);
            canvas.clip();
            canvas.newPath();
            canvas.paintShading(PdfShading.simpleAxial(canvas.getPdfWriter(),
                    left, bottom, right, top, INDIGO, PURPLE));
            canvas.restoreState();
        });
        return table;
    }

    private PdfPTable customerDetails(String name, String account, String period) throws Exception {
        PdfPTable table = fullWidth(3);
        table.setWidths(new float[] { 3, 3, 4 });
        table.setSpacingBefore(18);
        for (String label : new String[] { "CUSTOMER", "ACCOUNT NUMBER", "STATEMENT PERIOD" }) {
            table.addCell(cell(label, font(8, true, GREY), Color.WHITE, Element.ALIGN_LEFT));
        }
        for (String value : new String[] { name, account, period }) {
            table.addCell(cell(value, font(11, true, NAVY), Color.WHITE, Element.ALIGN_LEFT));
        }
        return table;
    }

    private PdfPTable summary(BigDecimal credit, BigDecimal debit, BigDecimal closing) throws Exception {
        PdfPTable table = fullWidth(3);
        table.setSpacingBefore(14);
        table.addCell(card("TOTAL CREDIT", credit, GREEN));
        table.addCell(card("TOTAL DEBIT", debit, RED));
        table.addCell(card("CLOSING BALANCE", closing, PURPLE));
        return table;
    }

    private PdfPCell card(String label, BigDecimal value, Color color) {
        PdfPCell c = new PdfPCell();
        c.setBackgroundColor(LIGHT);
        c.setBorderColor(Color.WHITE);
        c.setBorderWidth(3);
        c.setPadding(10);
        c.addElement(new Phrase(label, font(8, true, GREY)));
        c.addElement(new Phrase("INR " + money(value), font(14, true, color)));
        return c;
    }

    private PdfPTable transactions(List<StatementResponse> statements) throws Exception {
        PdfPTable table = fullWidth(5);
        table.setWidths(new float[] { 2.6f, 2.2f, 2.8f, 2.1f, 2.1f });
        table.setSpacingBefore(18);
        table.setHeaderRows(1); // repeat the header on every page

        String[] heads = { "TXN NO", "TYPE", "DATE", "AMOUNT", "BALANCE" };
        for (int i = 0; i < heads.length; i++) {
            table.addCell(cell(heads[i], font(8, true, Color.WHITE), PURPLE,
                    i >= 3 ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT));
        }

        int row = 0;
        for (StatementResponse s : statements) {
            Color bg = row++ % 2 == 0 ? Color.WHITE : LIGHT;
            String type = s.getTransactionType().name();
            Color color = NAVY;
            String sign = "";
            if (type.equals("DEPOSIT")) {
                color = GREEN;
                sign = "+ ";
            } else if (type.equals("WITHDRAW") || type.equals("LOAN_REPAYMENT")) {
                color = RED;
                sign = "- ";
            }

            PdfPCell[] cells = {
                    cell(s.getTransactionNumber(), font(8.5f, true, NAVY), bg, Element.ALIGN_LEFT),
                    cell(type.replace('_', ' '), font(8.5f, false, NAVY), bg, Element.ALIGN_LEFT),
                    cell(DATE.format(s.getTransactionDate()), font(8.5f, false, GREY), bg, Element.ALIGN_LEFT),
                    cell(sign + money(s.getAmount()), font(9, true, color), bg, Element.ALIGN_RIGHT),
                    cell(money(s.getCurrentBalance()), font(9, false, NAVY), bg, Element.ALIGN_RIGHT)
            };
            for (PdfPCell c : cells) {
                c.setBorder(Rectangle.BOTTOM);
                c.setBorderColor(LINE);
                table.addCell(c);
            }
        }
        return table;
    }

    private static PdfPTable fullWidth(int columns) {
        PdfPTable table = new PdfPTable(columns);
        table.setWidthPercentage(100);
        return table;
    }

    private static PdfPCell cell(String text, Font font, Color bg, int align) {
        PdfPCell c = new PdfPCell(new Phrase(text, font));
        c.setBackgroundColor(bg);
        c.setHorizontalAlignment(align);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(7);
        return c;
    }

    private static Font font(float size, boolean bold, Color color) {
        return FontFactory.getFont(bold ? FontFactory.HELVETICA_BOLD : FontFactory.HELVETICA,
                size, Font.NORMAL, color);
    }

    // Indian digit grouping: 515000 -> 5,15,000.00
    private static String money(BigDecimal value) {
        String plain = value.abs().setScale(2, RoundingMode.HALF_UP).toPlainString();
        int dot = plain.indexOf('.');
        String whole = plain.substring(0, dot);
        if (whole.length() > 3) {
            String head = whole.substring(0, whole.length() - 3);
            whole = head.replaceAll("\\B(?=(\\d{2})+$)", ",") + "," + whole.substring(whole.length() - 3);
        }
        return (value.signum() < 0 ? "-" : "") + whole + plain.substring(dot);
    }

    private static class Footer extends PdfPageEventHelper {
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            Font f = font(8, false, GREY);
            ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_LEFT,
                    new Phrase("This is a computer-generated statement.", f), document.left(), 30, 0);
            ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_RIGHT,
                    new Phrase("Page " + writer.getPageNumber(), f), document.right(), 30, 0);
        }
    }
}