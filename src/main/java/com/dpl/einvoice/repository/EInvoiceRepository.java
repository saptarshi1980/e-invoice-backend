package com.dpl.einvoice.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class EInvoiceRepository {

    private final JdbcTemplate jdbcTemplate;

    public EInvoiceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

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

    public List<Map<String, Object>> findInvoicesByAckDate(String ackDate) {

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
}