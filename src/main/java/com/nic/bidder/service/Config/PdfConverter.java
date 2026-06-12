package com.nic.bidder.service.Config;

import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.html2pdf.resolver.font.DefaultFontProvider;
import com.itextpdf.io.source.ByteArrayOutputStream;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import org.springframework.stereotype.Component;

@Component
public class PdfConverter {

    public byte[] generatePDF(String processedHtml) {
        try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {

            ConverterProperties converterProperties = new ConverterProperties();

            DefaultFontProvider fontProvider =
                    new DefaultFontProvider(false, true, false);

            converterProperties.setFontProvider(fontProvider);

            HtmlConverter.convertToPdf(
                    processedHtml,
                    byteArrayOutputStream,
                    converterProperties
            );

            return byteArrayOutputStream.toByteArray();

        } catch (Exception ex) {
            throw new RuntimeException("Error generating PDF", ex);
        }
    }
}
