package io.github.wkktoria.pogodynka.infrastructure.report;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfName;
import com.lowagie.text.pdf.PdfString;
import com.lowagie.text.pdf.PdfWriter;
import io.github.wkktoria.pogodynka.application.port.out.ReportWriter;
import io.github.wkktoria.pogodynka.domain.Weather;
import io.github.wkktoria.pogodynka.domain.exception.ReportGenerationProblemException;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

public class OpenPdfReportWriter implements ReportWriter {
    @Override
    public void write(final String filePath,
                      final Weather weather,
                      final Map<String, String> labels,
                      final Locale locale) throws ReportGenerationProblemException {
        try (Document document = new Document()) {
            final PdfWriter instance = PdfWriter.getInstance(document, new FileOutputStream(filePath));

            document.open();
            instance.getInfo().put(PdfName.CREATOR, new PdfString(Document.getVersion()));

            final Image weatherIcon = Image.getInstance(weather.imageSource());
            weatherIcon.setAlignment(Element.ALIGN_CENTER);
            document.add(weatherIcon);

            final Paragraph title = new Paragraph(labels.get(LABEL_TITLE));
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            final Paragraph generateDate = new Paragraph(
                    "(" + LocalDateTime.now()
                            .format(DateTimeFormatter.ofPattern("HH:mm:ss, dd MMM yyyy", locale)) + ")"
            );
            generateDate.setAlignment(Element.ALIGN_CENTER);
            document.add(generateDate);

            document.add(new Paragraph(labels.get(LABEL_LOCATION) + ": " + weather.location().value()));
            document.add(new Paragraph(labels.get(LABEL_TEMPERATURE) + ": " + weather.temperature() + "°C"));
            document.add(new Paragraph(labels.get(LABEL_HUMIDITY) + ": " + weather.humidity() + "%"));
            document.add(new Paragraph(labels.get(LABEL_WIND_SPEED) + ": " + weather.windSpeed() + " m/s"));
            document.add(new Paragraph(labels.get(LABEL_PRESSURE) + ": " + weather.pressure() + " hPa"));
        } catch (IOException e) {
            throw new ReportGenerationProblemException();
        }
    }
}
