package com.vaxslot.record;

import com.vaxslot.record.dto.VaccinationRecordResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
@Slf4j
public class PdfCertificateService {

    public byte[] generateCertificatePdf(VaccinationRecord record) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(document, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 20);
                cs.newLineAtOffset(150, 750);
                cs.showText("VAXSLOT VACCINATION CERTIFICATE");
                cs.endText();

                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                cs.newLineAtOffset(50, 700);
                cs.showText("Certificate Number: " + record.getCertNumber());
                cs.newLineAtOffset(0, -25);

                String name = record.getDependent() != null ? record.getDependent().getFullName() : record.getUser().getFullName();
                cs.showText("Patient Name: " + name);
                cs.newLineAtOffset(0, -20);
                cs.showText("Document Number: " + record.getUser().getDocumentNumber());
                cs.newLineAtOffset(0, -20);
                cs.showText("Vaccine: " + record.getVaccine().getName() + " (" + record.getVaccine().getManufacturer() + ")");
                cs.newLineAtOffset(0, -20);
                cs.showText("Dose: " + record.getDoseNumber() + " of " + record.getTotalDoses());
                cs.newLineAtOffset(0, -20);
                cs.showText("Center: " + record.getCenter().getName() + ", " + record.getCenter().getCity());
                cs.newLineAtOffset(0, -20);
                cs.showText("Date Administered: " + record.getVaccinatedAt().toString());
                cs.newLineAtOffset(0, -20);
                cs.showText("Administered By: " + record.getAdministeredBy());
                cs.newLineAtOffset(0, -20);
                cs.showText("Batch Number: " + record.getBatchNumber());
                cs.newLineAtOffset(0, -40);

                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_OBLIQUE), 10);
                cs.showText("Digitally Verified by VaxSlot Official Authority - " + System.currentTimeMillis());
                cs.endText();
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            document.save(baos);
            return baos.toByteArray();
        }
    }
}
