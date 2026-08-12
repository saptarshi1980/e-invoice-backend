package com.dpl.einvoice.controller;

import com.dpl.einvoice.service.EInvoicePdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
public class EInvoicePdfController {

    private final EInvoicePdfService eInvoicePdfService;

    public EInvoicePdfController(
            EInvoicePdfService eInvoicePdfService) {

        this.eInvoicePdfService = eInvoicePdfService;
    }

    @GetMapping(
            value = "/pdf",
            produces = MediaType.APPLICATION_PDF_VALUE
    )
    public ResponseEntity<byte[]> generatePdf(
            @RequestParam String ackDate) {

        byte[] pdf =
                eInvoicePdfService.generateInvoicePdf(ackDate);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"e-invoices-" + ackDate + ".pdf\""
                )
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}