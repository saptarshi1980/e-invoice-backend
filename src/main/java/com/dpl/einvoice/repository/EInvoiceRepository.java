package com.dpl.einvoice.repository;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class EInvoiceRepository {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public EInvoiceRepository(
            JdbcTemplate jdbcTemplate,
            ObjectMapper objectMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    // ============================================================
    // GET INVOICE BY INV_NO
    // ============================================================

    public Map<String, Object> findInvoiceByInvNo(String invNo) {

        String sql = """
            SELECT
                INV_NO,
                JSON_STRING,
                ACK_NO,
                ACK_DATE,
                IRN,
                SIGNED_QR_CODE
            FROM E_INVOICE_IRN
            WHERE INV_NO = ?
            """;

        List<Map<String, Object>> rows =
                jdbcTemplate.queryForList(sql, invNo);

        if (rows.isEmpty()) {
            return null;
        }

        return rows.get(0);
    }


    // ============================================================
    // GET ALL INVOICES BY ACK DATE
    // ============================================================

    public List<Map<String, Object>> findInvoicesByAckDate(
            String ackDate) {

        String sql = """
                SELECT
                    INV_NO,
                    JSON_STRING,
                    ACK_NO,
                    ACK_DATE,
                    IRN,
                    SIGNED_QR_CODE
                FROM E_INVOICE_IRN
                WHERE ACK_DATE >= TO_DATE(?, 'DD-MM-YYYY')
                  AND ACK_DATE < TO_DATE(?, 'DD-MM-YYYY') + 1
                ORDER BY INV_NO
                """;

        return jdbcTemplate.queryForList(
                sql,
                ackDate,
                ackDate
        );
    }


    // ============================================================
    // GET INVOICES BY ACK DATE + TYPE
    //
    // IMPORTANT:
    // We first retrieve ALL invoices for the date and then
    // inspect every ItemList[].PrdDesc in Java.
    //
    // This avoids problems with:
    //   ItemList[0]
    //   Water + Arrear in same invoice
    //   different item ordering
    //   invoiceType not being same as PrdDesc
    // ============================================================

    public List<Map<String, Object>> findInvoicesByAckDateAndType(
            String ackDate,
            String invoiceType) {

        List<Map<String, Object>> allInvoices =
                findInvoicesByAckDate(ackDate);

        List<Map<String, Object>> filteredInvoices =
                new ArrayList<>();

        for (Map<String, Object> invoice : allInvoices) {

            Object jsonStringObject =
                    invoice.get("JSON_STRING");

            if (jsonStringObject == null) {
                continue;
            }

            String jsonString =
                    jsonStringObject.toString();

            try {

                JsonNode root =
                        objectMapper.readTree(jsonString);

                JsonNode itemList =
                        root.path("ItemList");

                if (!itemList.isArray()) {
                    continue;
                }

                boolean matched = false;

                for (JsonNode item : itemList) {

                    String description =
                            item.path("PrdDesc")
                                    .asText("")
                                    .trim()
                                    .toLowerCase();

                    if (matchesInvoiceType(
                            description,
                            invoiceType)) {

                        matched = true;
                        break;
                    }
                }

                if (matched) {
                    filteredInvoices.add(invoice);
                }

            } catch (Exception e) {

                throw new RuntimeException(
                        "Unable to parse JSON_STRING for invoice: "
                                + invoice.get("INV_NO"),
                        e
                );
            }
        }

        return filteredInvoices;
    }


    // ============================================================
    // INVOICE TYPE CLASSIFICATION
    // ============================================================

    private boolean matchesInvoiceType(
            String description,
            String invoiceType) {

        if (description == null) {
            description = "";
        }

        if (invoiceType == null) {
            return false;
        }

        switch (invoiceType.toUpperCase()) {

            // ----------------------------------------------------
            // WATER
            //
            // Water invoices can contain:
            //
            // Water(IP )
            // Arrear(IP )
            //
            // Therefore BOTH "water" and "arrear" are classified
            // as WATER.
            // ----------------------------------------------------

            case "WATER":

                return description.contains("water")
                        || description.contains("arrear");


            // ----------------------------------------------------
            // FLY ASH
            // ----------------------------------------------------

            case "FLY_ASH":

                return description.contains("fly ash");


            // ----------------------------------------------------
            // WATER BILL DELAY PAYMENT SURCHARGE
            // ----------------------------------------------------

            case "WATER_DPS":

                return description.contains("dps")
                        || description.contains("delay payment")
                        || description.contains("surcharge");


            // ----------------------------------------------------
            // LICENSE FEES
            // ----------------------------------------------------

            case "LICENSE":

                return description.contains("license")
                        || description.contains("lease");


            // ----------------------------------------------------
            // MISCELLANEOUS
            // ----------------------------------------------------

            case "MISC":

                return !description.contains("water")
                        && !description.contains("arrear")
                        && !description.contains("fly ash")
                        && !description.contains("license")
                        && !description.contains("lease")
                        && !description.contains("dps")
                        && !description.contains("delay payment")
                        && !description.contains("surcharge");


            default:

                return false;
        }
    }
}