package com.dpl.einvoice.service;

import com.dpl.einvoice.repository.EInvoiceRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class EInvoiceService {

    private final EInvoiceRepository eInvoiceRepository;

    private final ObjectMapper objectMapper;

    public EInvoiceService(
            EInvoiceRepository eInvoiceRepository,
            ObjectMapper objectMapper) {

        this.eInvoiceRepository = eInvoiceRepository;
        this.objectMapper = objectMapper;
    }

    public List<Map<String, Object>> getInvoicesByAckDate(String ackDate) {

        List<Map<String, Object>> rows =
                eInvoiceRepository.findInvoicesByAckDate(ackDate);

        List<Map<String, Object>> invoices = new ArrayList<>();

        for (Map<String, Object> row : rows) {

            Map<String, Object> invoice = new LinkedHashMap<>();

            invoice.put("invNo", row.get("INV_NO"));
            invoice.put("ackNo", row.get("ACK_NO"));
            invoice.put("ackDate", row.get("ACK_DATE"));
            invoice.put("irn", row.get("IRN"));
            invoice.put("signedQrCode", row.get("SIGNED_QR_CODE"));

            String jsonString = (String) row.get("JSON_STRING");

            try {
                Object invoiceJson =
                        objectMapper.readValue(jsonString, Object.class);

                invoice.put("invoice", invoiceJson);

            } catch (Exception e) {
                throw new RuntimeException(
                        "Unable to parse JSON_STRING for invoice: "
                                + row.get("INV_NO"), e);
            }

            invoices.add(invoice);
        }

        return invoices;
    }
}