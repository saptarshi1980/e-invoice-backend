package com.dpl.einvoice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class EInvoicePdfService {

    private final EInvoiceService eInvoiceService;
    private final ObjectMapper objectMapper;

    public EInvoicePdfService(
            EInvoiceService eInvoiceService,
            ObjectMapper objectMapper) {

        this.eInvoiceService = eInvoiceService;
        this.objectMapper = objectMapper;
    }

    public byte[] generateInvoicePdf(String ackDate) {

        try {

            /*
             * Get ALL invoices for the acknowledgement date.
             */
            List<Map<String, Object>> invoices =
                    eInvoiceService.getInvoicesByAckDate(ackDate);

            if (invoices == null || invoices.isEmpty()) {
                throw new RuntimeException(
                        "No invoices found for acknowledgement date: "
                                + ackDate
                );
            }

            ByteArrayOutputStream outputStream =
                    new ByteArrayOutputStream();

            /*
             * A4 page.
             */
            Document document = new Document(
                    PageSize.A4,
                    25,
                    25,
                    25,
                    25
            );

            PdfWriter.getInstance(document, outputStream);

            document.open();

            boolean firstInvoice = true;

            /*
             * One invoice = one page.
             *
             * ItemList inside an invoice can contain
             * one or multiple line items.
             */
            for (Map<String, Object> invoice : invoices) {

                if (!firstInvoice) {
                    document.newPage();
                }

                firstInvoice = false;

                addInvoice(document, invoice);
            }

            document.close();

            return outputStream.toByteArray();

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to generate e-invoice PDF for acknowledgement date: "
                            + ackDate,
                    e
            );
        }
    }


    private void addInvoice(
            Document document,
            Map<String, Object> invoice) throws Exception {

        /*
         * IMPORTANT:
         *
         * EInvoiceService returns the "invoice" object
         * as a LinkedHashMap.
         *
         * Therefore we cannot cast it directly to JsonNode.
         *
         * Convert the LinkedHashMap to JsonNode using
         * ObjectMapper.
         */
        Object invoiceObject = invoice.get("invoice");

        JsonNode json =
                objectMapper.valueToTree(invoiceObject);


        /*
         * 1. Header
         */
        addHeader(document, invoice, json);

        /*
         * 2. e-Invoice Details
         */
        addEInvoiceDetails(document, invoice);

        /*
         * 3. Transaction Details
         */
        addTransactionDetails(document, json);

        /*
         * 4. Party Details
         */
        addPartyDetails(document, json);

        /*
         * 5. Goods / Services
         */
        addItems(document, json);

        /*
         * 6. Tax and invoice totals
         */
        addTotals(document, json);

        /*
         * 7. Footer / barcode / signature
         */
        addFooter(document, invoice);
    }


    // ============================================================
    // HEADER
    // ============================================================

    private void addHeader(
            Document document,
            Map<String, Object> invoice,
            JsonNode json) throws Exception {

        PdfPTable table = new PdfPTable(2);

        table.setWidthPercentage(100);

        table.setWidths(new float[]{70, 30});

        /*
         * Supplier GSTIN + Name
         */
        PdfPCell leftCell = new PdfPCell();

        leftCell.setBorder(Rectangle.NO_BORDER);
        leftCell.setPadding(3);

        String gstin =
                text(json, "/SellerDtls/Gstin");

        String supplierName =
                text(json, "/SellerDtls/LglNm");

        Paragraph gst =
                new Paragraph(
                        gstin,
                        FontFactory.getFont(
                                FontFactory.HELVETICA,
                                11,
                                Font.BOLD
                        )
                );

        Paragraph name =
                new Paragraph(
                        supplierName,
                        FontFactory.getFont(
                                FontFactory.HELVETICA,
                                11,
                                Font.BOLD
                        )
                );

        leftCell.addElement(gst);
        leftCell.addElement(name);

        table.addCell(leftCell);


        /*
         * QR Code
         */
        PdfPCell qrCell = new PdfPCell();

        qrCell.setBorder(Rectangle.NO_BORDER);
        qrCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        String signedQrCode =
                String.valueOf(invoice.get("signedQrCode"));

        Image qrImage =
                createQrImage(signedQrCode);

        qrImage.scaleToFit(125, 125);

        qrCell.addElement(qrImage);

        table.addCell(qrCell);

        document.add(table);

        document.add(new Paragraph(" "));
    }


    // ============================================================
    // E-INVOICE DETAILS
    // ============================================================

    private void addEInvoiceDetails(
            Document document,
            Map<String, Object> invoice) {

        PdfPTable table =
                createSectionTable("1. e-Invoice Details", 1);

        String irn =
                String.valueOf(invoice.get("irn"));

        String ackNo =
                String.valueOf(invoice.get("ackNo"));

        String ackDate =
                formatDate(invoice.get("ackDate"));

        PdfPCell cell =
                new PdfPCell();

        cell.setPadding(5);

        Paragraph paragraph =
                new Paragraph();

        paragraph.add(
                bold("IRN : ")
        );

        paragraph.add(
                normal(irn)
        );

        paragraph.add(
                bold("    Ack No. : ")
        );

        paragraph.add(
                normal(ackNo)
        );

        paragraph.add(
                bold("    Ack Date : ")
        );

        paragraph.add(
                normal(ackDate)
        );

        cell.addElement(paragraph);

        table.addCell(cell);

        document.add(table);
    }


    // ============================================================
    // TRANSACTION DETAILS
    // ============================================================

    private void addTransactionDetails(
            Document document,
            JsonNode json) {

        PdfPTable table =
                createSectionTable(
                        "2. Transaction Details",
                        2
                );

        String supplyType =
                text(json, "/TranDtls/SupTyp");

        String invoiceNo =
                text(json, "/DocDtls/No");

        String invoiceDate =
                text(json, "/DocDtls/Dt");

        String documentType =
                text(json, "/DocDtls/Typ");

        String placeOfSupply =
                getStateName(
                        text(json, "/BuyerDtls/Stcd")
                );

        String igstApplicable =
                "Y".equalsIgnoreCase(
                        text(json, "/TranDtls/IgstOnIntra")
                )
                        ? "Yes"
                        : "No";


        addLabelValue(
                table,
                "Supply type Code",
                supplyType
        );

        addLabelValue(
                table,
                "Document No.",
                invoiceNo
        );

        addLabelValue(
                table,
                "IGST applicable despite Supplier and Recipient located in same State",
                igstApplicable
        );

        addLabelValue(
                table,
                "Place of Supply",
                placeOfSupply
        );

        addLabelValue(
                table,
                "Document Type",
                getDocumentType(documentType)
        );

        addLabelValue(
                table,
                "Document Date",
                invoiceDate
        );

        document.add(table);
    }


    // ============================================================
    // PARTY DETAILS
    // ============================================================

    private void addPartyDetails(
            Document document,
            JsonNode json) {

        PdfPTable section =
                createSectionTable(
                        "3. Party Details",
                        2
                );

        /*
         * Supplier
         */
        StringBuilder supplier =
                new StringBuilder();

        supplier.append("GSTIN : ")
                .append(text(json, "/SellerDtls/Gstin"))
                .append("\n");

        supplier.append(
                text(json, "/SellerDtls/LglNm")
        ).append("\n");

        supplier.append(
                text(json, "/SellerDtls/Addr1")
        ).append(" ");

        supplier.append(
                text(json, "/SellerDtls/Addr2")
        ).append("\n");

        supplier.append(
                text(json, "/SellerDtls/Loc")
        ).append(" ");

        supplier.append(
                text(json, "/SellerDtls/Pin")
        ).append("\n");

        supplier.append(
                getStateName(
                        text(json, "/SellerDtls/Stcd")
                )
        ).append("\n");

        supplier.append(
                text(json, "/SellerDtls/Ph")
        ).append(" ");

        supplier.append(
                cleanEmail(
                        text(json, "/SellerDtls/Em")
                )
        );


        /*
         * Recipient
         */
        StringBuilder recipient =
                new StringBuilder();

        recipient.append("GSTIN : ")
                .append(text(json, "/BuyerDtls/Gstin"))
                .append("\n");

        recipient.append(
                text(json, "/BuyerDtls/LglNm")
        ).append("\n");

        recipient.append(
                text(json, "/BuyerDtls/Addr1")
        ).append(" ");

        recipient.append(
                text(json, "/BuyerDtls/Addr2")
        ).append("\n");

        recipient.append(
                text(json, "/BuyerDtls/Pin")
        ).append(" ");

        recipient.append(
                getStateName(
                        text(json, "/BuyerDtls/Stcd")
                )
        ).append("\n");

        recipient.append(
                "Place of Supply: "
        ).append(
                getStateName(
                        text(json, "/BuyerDtls/Pos")
                )
        ).append("\n");

        recipient.append(
                text(json, "/BuyerDtls/Ph")
        ).append(" ");

        recipient.append(
                cleanEmail(
                        text(json, "/BuyerDtls/Em")
                )
        );


        PdfPCell supplierCell =
                new PdfPCell(
                        new Paragraph(
                                "Supplier :\n" +
                                        supplier,
                                FontFactory.getFont(
                                        FontFactory.HELVETICA,
                                        7
                                )
                        )
                );

        supplierCell.setPadding(5);

        section.addCell(supplierCell);


        PdfPCell recipientCell =
                new PdfPCell(
                        new Paragraph(
                                "Recipient :\n" +
                                        recipient,
                                FontFactory.getFont(
                                        FontFactory.HELVETICA,
                                        7
                                )
                        )
                );

        recipientCell.setPadding(5);

        section.addCell(recipientCell);


        /*
         * Dispatch From
         */
        String dispatch =
                buildDispatchDetails(json);

        section.addCell(
                new PdfPCell(
                        new Paragraph(
                                "Dispatch From :\n" + dispatch,
                                FontFactory.getFont(
                                        FontFactory.HELVETICA,
                                        7
                                )
                        )
                )
        );


        /*
         * Ship To
         */
        String shipTo =
                buildShipToDetails(json);

        section.addCell(
                new PdfPCell(
                        new Paragraph(
                                "Ship To :\n" + shipTo,
                                FontFactory.getFont(
                                        FontFactory.HELVETICA,
                                        7
                                )
                        )
                )
        );

        document.add(section);
    }


    // ============================================================
    // ITEMS
    // ============================================================

    private void addItems(
            Document document,
            JsonNode json) {

        document.add(
                sectionTitle(
                        "4. Details of Goods / Services"
                )
        );

        JsonNode items =
                json.path("ItemList");

        PdfPTable table =
                new PdfPTable(11);

        table.setWidthPercentage(100);

        table.setWidths(
                new float[]{
                        5, 15, 9, 8, 6, 9,
                        8, 10, 12, 8, 10
                }
        );

        addHeaderCell(table, "SlNo");
        addHeaderCell(table, "Item Description");
        addHeaderCell(table, "HSN Code");
        addHeaderCell(table, "Quantity");
        addHeaderCell(table, "Unit");
        addHeaderCell(table, "Unit Price(Rs)");
        addHeaderCell(table, "Discount(Rs)");
        addHeaderCell(table, "Taxable Amount(Rs)");
        addHeaderCell(table, "Tax Rate");
        addHeaderCell(table, "Other charges");
        addHeaderCell(table, "Total");


        /*
         * ItemList can contain one OR many items.
         */
        for (JsonNode item : items) {

            addCell(table, text(item, "/SlNo"));
            addCell(table, text(item, "/PrdDesc"));
            addCell(table, text(item, "/HsnCd"));
            addCell(table, number(item, "/Qty"));
            addCell(table, text(item, "/Unit"));
            addCell(table, number(item, "/UnitPrice"));
            addCell(table, number(item, "/Discount"));
            addCell(table, number(item, "/AssAmt"));

            String taxRate =
                    number(item, "/GstRt")
                            + " + "
                            + number(item, "/CesRt")
                            + " + "
                            + number(item, "/StateCesRt")
                            + " + "
                            + number(item, "/CesNonAdvlAmt");

            addCell(table, taxRate);

            addCell(
                    table,
                    number(item, "/OthChrg")
            );

            addCell(
                    table,
                    number(item, "/TotItemVal")
            );
        }

        document.add(table);
    }


    // ============================================================
    // TOTALS
    // ============================================================

    private void addTotals(
            Document document,
            JsonNode json) {

        JsonNode val =
                json.path("ValDtls");

        PdfPTable table =
                new PdfPTable(10);

        table.setWidthPercentage(100);

        table.setWidths(
                new float[]{
                        12, 10, 10, 10, 10,
                        10, 10, 12, 12, 14
                }
        );

        addHeaderCell(table, "Tax'ble Amt");
        addHeaderCell(table, "CGST Amt");
        addHeaderCell(table, "SGST Amt");
        addHeaderCell(table, "IGST Amt");
        addHeaderCell(table, "CESS Amt");
        addHeaderCell(table, "State CESS");
        addHeaderCell(table, "Discount");
        addHeaderCell(table, "Other Charges");
        addHeaderCell(table, "Round off Amt");
        addHeaderCell(table, "Tot Inv. Amt");

        addCell(table, number(val, "/AssVal"));
        addCell(table, number(val, "/CgstVal"));
        addCell(table, number(val, "/SgstVal"));
        addCell(table, number(val, "/IgstVal"));
        addCell(table, number(val, "/CesVal"));
        addCell(table, number(val, "/StCesVal"));
        addCell(table, number(val, "/Discount"));
        addCell(table, number(val, "/OthChrg"));
        addCell(table, number(val, "/RndOffAmt"));
        addCell(table, number(val, "/TotInvVal"));

        document.add(table);
    }


    // ============================================================
    // FOOTER
    // ============================================================

    private void addFooter(
            Document document,
            Map<String, Object> invoice) throws Exception {

        document.add(new Paragraph(" "));

        PdfPTable table =
                new PdfPTable(2);

        table.setWidthPercentage(100);

        table.setWidths(
                new float[]{65, 35}
        );

        /*
         * Left
         */
        PdfPCell left =
                new PdfPCell();

        left.setBorder(Rectangle.NO_BORDER);

        left.addElement(
                new Paragraph(
                        "Generated By : "
                                + "19AABCT0595M1ZU",
                        boldFont(7)
                )
        );

        left.addElement(
                new Paragraph(
                        "Print Date : "
                                + new SimpleDateFormat(
                                "dd-MM-yyyy HH:mm:ss"
                        ).format(new Date()),
                        boldFont(7)
                )
        );

        table.addCell(left);


        /*
         * Right - NIC signature
         */
        PdfPCell right =
                new PdfPCell();

        right.setBorder(Rectangle.NO_BORDER);
        right.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );

        right.addElement(
                new Paragraph(
                        "Digitally Signed by NIC-IRP",
                        boldFont(7)
                )
        );

        right.addElement(
                new Paragraph(
                        "on :" +
                                formatDate(
                                        invoice.get("ackDate")
                                ),
                        boldFont(7)
                )
        );

        table.addCell(right);

        document.add(table);


        /*
         * Ack Number barcode
         */
        String ackNo =
                String.valueOf(invoice.get("ackNo"));

        Image barcode =
                createBarcode(ackNo);

        barcode.scaleToFit(230, 50);

        barcode.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(barcode);

        Paragraph ack =
                new Paragraph(
                        ackNo,
                        FontFactory.getFont(
                                FontFactory.HELVETICA,
                                7
                        )
                );

        ack.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(ack);
    }


    // ============================================================
    // QR CODE
    // ============================================================

    private Image createQrImage(
            String data) throws Exception {

        BitMatrix matrix =
                new MultiFormatWriter().encode(
                        data,
                        BarcodeFormat.QR_CODE,
                        300,
                        300
                );

        BufferedImage bufferedImage =
                MatrixToImageWriter.toBufferedImage(
                        matrix
                );

        ByteArrayOutputStream baos =
                new ByteArrayOutputStream();

        javax.imageio.ImageIO.write(
                bufferedImage,
                "PNG",
                baos
        );

        return Image.getInstance(
                baos.toByteArray()
        );
    }


    // ============================================================
    // BARCODE
    // ============================================================

    private Image createBarcode(
            String value) throws Exception {

        BitMatrix matrix =
                new MultiFormatWriter().encode(
                        value,
                        BarcodeFormat.CODE_128,
                        500,
                        80
                );

        BufferedImage bufferedImage =
                MatrixToImageWriter.toBufferedImage(
                        matrix
                );

        ByteArrayOutputStream baos =
                new ByteArrayOutputStream();

        javax.imageio.ImageIO.write(
                bufferedImage,
                "PNG",
                baos
        );

        return Image.getInstance(
                baos.toByteArray()
        );
    }


    // ============================================================
    // HELPERS
    // ============================================================

    private PdfPTable createSectionTable(
            String title,
            int columns) {

        PdfPTable table =
                new PdfPTable(columns);

        table.setWidthPercentage(100);

        PdfPCell titleCell =
                new PdfPCell(
                        new Paragraph(
                                title,
                                FontFactory.getFont(
                                        FontFactory.HELVETICA,
                                        8,
                                        Font.BOLD
                                )
                        )
                );

        titleCell.setColspan(columns);
        titleCell.setPadding(4);

        table.addCell(titleCell);

        return table;
    }


    private Paragraph sectionTitle(
            String title) {

        Paragraph p =
                new Paragraph(
                        title,
                        FontFactory.getFont(
                                FontFactory.HELVETICA,
                                8,
                                Font.BOLD
                        )
                );

        p.setSpacingBefore(4);
        p.setSpacingAfter(3);

        return p;
    }


    private void addHeaderCell(
            PdfPTable table,
            String value) {

        PdfPCell cell =
                new PdfPCell(
                        new Paragraph(
                                value,
                                FontFactory.getFont(
                                        FontFactory.HELVETICA,
                                        6,
                                        Font.BOLD
                                )
                        )
                );

        cell.setHorizontalAlignment(
                Element.ALIGN_CENTER
        );

        cell.setVerticalAlignment(
                Element.ALIGN_MIDDLE
        );

        cell.setPadding(3);

        table.addCell(cell);
    }


    private void addCell(
            PdfPTable table,
            String value) {

        PdfPCell cell =
                new PdfPCell(
                        new Paragraph(
                                value == null ? "" : value,
                                FontFactory.getFont(
                                        FontFactory.HELVETICA,
                                        6
                                )
                        )
                );

        cell.setPadding(3);

        cell.setVerticalAlignment(
                Element.ALIGN_MIDDLE
        );

        table.addCell(cell);
    }


    private void addLabelValue(
            PdfPTable table,
            String label,
            String value) {

        PdfPCell labelCell =
                new PdfPCell(
                        new Paragraph(
                                label,
                                boldFont(7)
                        )
                );

        labelCell.setPadding(4);

        table.addCell(labelCell);


        PdfPCell valueCell =
                new PdfPCell(
                        new Paragraph(
                                value,
                                normalFont(7)
                        )
                );

        valueCell.setPadding(4);

        table.addCell(valueCell);
    }


    private String text(
            JsonNode node,
            String path) {

        JsonNode value =
                node.at(path);

        if (value == null || value.isMissingNode()
                || value.isNull()) {

            return "";
        }

        return value.asText("");
    }


    private String number(
            JsonNode node,
            String path) {

        JsonNode value =
                node.at(path);

        if (value == null || value.isMissingNode()
                || value.isNull()) {

            return "0.00";
        }

        if (value.isNumber()) {

            return String.format(
                    "%.2f",
                    value.asDouble()
            );
        }

        return value.asText();
    }


    private String formatDate(
            Object value) {

        if (value == null) {
            return "";
        }

        if (value instanceof Date) {

            return new SimpleDateFormat(
                    "dd-MM-yyyy HH:mm:ss"
            ).format((Date) value);
        }

        String str =
                value.toString();

        /*
         * Handle ISO date returned by JSON.
         */
        if (str.contains("T")) {

            try {

                String datePart =
                        str.substring(0, 10);

                String timePart =
                        str.substring(11, 19);

                Date date =
                        new SimpleDateFormat(
                                "yyyy-MM-dd"
                        ).parse(datePart);

                return new SimpleDateFormat(
                        "dd-MM-yyyy"
                ).format(date)
                        + " "
                        + timePart;

            } catch (Exception ignored) {
            }
        }

        return str;
    }


    private String cleanEmail(
            String email) {

        if (email == null) {
            return "";
        }

        return email
                .replace("[", "")
                .replace("]", "")
                .replace("mailto\\:", "")
                .replace("mailto:", "");
    }


    private String getDocumentType(
            String type) {

        if ("INV".equalsIgnoreCase(type)) {
            return "Tax Invoice";
        }

        return type;
    }


    private String getStateName(
            String stateCode) {

        if ("19".equals(stateCode)) {
            return "WEST BENGAL";
        }

        return stateCode;
    }


    private String buildDispatchDetails(
            JsonNode json) {

        JsonNode node =
                json.path("DispDtls");

        return text(node, "/Nm") + "\n"
                + text(node, "/Addr1") + " "
                + text(node, "/Addr2") + "\n"
                + text(node, "/Pin") + " "
                + getStateName(
                text(node, "/Stcd")
        );
    }


    private String buildShipToDetails(
            JsonNode json) {

        JsonNode node =
                json.path("ShipDtls");

        return "GSTIN : "
                + text(node, "/Gstin") + "\n"
                + text(node, "/LglNm") + "\n"
                + text(node, "/Addr1") + " "
                + text(node, "/Addr2") + "\n"
                + text(node, "/Pin") + " "
                + getStateName(
                text(node, "/Stcd")
        );
    }


    private Font boldFont(float size) {

        return FontFactory.getFont(
                FontFactory.HELVETICA,
                size,
                Font.BOLD
        );
    }


    private Font normalFont(float size) {

        return FontFactory.getFont(
                FontFactory.HELVETICA,
                size,
                Font.NORMAL
        );
    }


    private Chunk bold(String text) {

        return new Chunk(
                text,
                boldFont(7)
        );
    }


    private Chunk normal(String text) {

        return new Chunk(
                text,
                normalFont(7)
        );
    }
}