package cn.cloudtuku.render;

import cn.cloudtuku.ai.model.TravelItinerary;
import cn.cloudtuku.model.dto.DestinationContext;
import com.alibaba.fastjson2.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Renders structured itinerary JSON into visually stunning HTML pages and PDF files.
 *
 * Uses Thymeleaf for HTML templating and openhtmltopdf for PDF conversion.
 * This is the #5 most critical file - the final output the user sees and shares.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HtmlPdfRenderer {

    private final TemplateEngine templateEngine;
    private final StorageService storageService;

    @Value("${storage.type}")
    private String storageType;

    /**
     * Render itinerary to HTML and store in OSS/MinIO.
     * Returns the public URL of the HTML page.
     */
    public String renderHtml(TravelItinerary itinerary, DestinationContext context) {
        Context thymeleafContext = buildThymeleafContext(itinerary, context);

        String html = templateEngine.process("itinerary/detail", thymeleafContext);

        String objectKey = "itineraries/" + generateKey() + ".html";
        return storageService.uploadHtml(objectKey, html);
    }

    /**
     * Render itinerary to PDF and store in OSS/MinIO.
     * Returns the public URL of the PDF file.
     */
    public String renderPdf(TravelItinerary itinerary, DestinationContext context) {
        Context thymeleafContext = buildThymeleafContext(itinerary, context);

        // First render HTML, then convert to PDF via openhtmltopdf
        String html = templateEngine.process("itinerary/pdf", thymeleafContext);

        try {
            byte[] pdfBytes = convertHtmlToPdf(html);
            String objectKey = "itineraries/" + generateKey() + ".pdf";
            return storageService.uploadPdf(objectKey, pdfBytes);
        } catch (Exception e) {
            log.error("PDF generation failed, falling back to HTML only", e);
            return null;
        }
    }

    private Context buildThymeleafContext(TravelItinerary itinerary, DestinationContext context) {
        Context ctx = new Context(Locale.CHINA);

        // Itinerary data
        ctx.setVariable("title", itinerary.getTitle());
        ctx.setVariable("summary", itinerary.getSummary());
        ctx.setVariable("days", itinerary.getDays());
        ctx.setVariable("travelTips", itinerary.getTravelTips());
        ctx.setVariable("packingList", itinerary.getPackingList());

        // Budget
        if (itinerary.getBudgetEstimate() != null) {
            ctx.setVariable("budgetMin", itinerary.getBudgetEstimate().getTotalMin());
            ctx.setVariable("budgetMax", itinerary.getBudgetEstimate().getTotalMax());
            ctx.setVariable("budgetBreakdown", itinerary.getBudgetEstimate().getBreakdown());
        }

        // Weather
        ctx.setVariable("weatherForecast", context.getWeatherForecast());

        // Images by POI
        ctx.setVariable("poiImages", context.getPoiImages() != null
                ? context.getPoiImages() : Map.of());

        // Metadata
        ctx.setVariable("destination", context.getDestination());
        ctx.setVariable("generatedDate",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")));
        ctx.setVariable("totalDays", itinerary.getDays() != null ? itinerary.getDays().size() : 0);

        return ctx;
    }

    private byte[] convertHtmlToPdf(String html) throws Exception {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            com.openhtmltopdf.pdfboxout.PdfRendererBuilder builder =
                    new com.openhtmltopdf.pdfboxout.PdfRendererBuilder();

            builder.useFastMode();
            builder.withHtmlContent(html, null);
            // Chinese font embedding will be configured per deployment environment
            // See: https://github.com/openhtmltopdf/openhtmltopdf/wiki/FAQ
            builder.toStream(baos);
            builder.run();
            return baos.toByteArray();
        }
    }

    private String generateKey() {
        return UUID.randomUUID().toString().substring(0, 8)
                + "_"
                + System.currentTimeMillis() % 1000000;
    }

    /**
     * Storage abstraction layer.
     */
    @Component
    @RequiredArgsConstructor
    public static class StorageService {

        @Value("${storage.minio.endpoint}")
        private String minioEndpoint;

        @Value("${storage.minio.access-key}")
        private String minioAccessKey;

        @Value("${storage.minio.secret-key}")
        private String minioSecretKey;

        @Value("${storage.minio.bucket}")
        private String bucket;

        @Value("${storage.type}")
        private String storageType;

        public String uploadHtml(String objectKey, String html) {
            if ("minio".equals(storageType)) {
                return uploadToMinio(objectKey, html.getBytes(StandardCharsets.UTF_8), "text/html");
            }
            // Fallback: save to local temp
            return saveToLocal(objectKey, html.getBytes(StandardCharsets.UTF_8));
        }

        public String uploadPdf(String objectKey, byte[] pdfBytes) {
            if ("minio".equals(storageType)) {
                return uploadToMinio(objectKey, pdfBytes, "application/pdf");
            }
            return saveToLocal(objectKey, pdfBytes);
        }

        private String uploadToMinio(String objectKey, byte[] data, String contentType) {
            try {
                var minioClient = io.minio.MinioClient.builder()
                        .endpoint(minioEndpoint)
                        .credentials(minioAccessKey, minioSecretKey)
                        .build();

                if (!minioClient.bucketExists(
                        io.minio.BucketExistsArgs.builder().bucket(bucket).build())) {
                    minioClient.makeBucket(
                            io.minio.MakeBucketArgs.builder().bucket(bucket).build());
                }

                minioClient.putObject(
                        io.minio.PutObjectArgs.builder()
                                .bucket(bucket)
                                .object(objectKey)
                                .stream(new java.io.ByteArrayInputStream(data), data.length, -1)
                                .contentType(contentType)
                                .build());

                return minioEndpoint + "/" + bucket + "/" + objectKey;
            } catch (Exception e) {
                log.error("MinIO upload failed", e);
                return saveToLocal(objectKey, data);
            }
        }

        private String saveToLocal(String objectKey, byte[] data) {
            try {
                Path dir = Path.of("data", "storage");
                Path file = dir.resolve(objectKey);
                Files.createDirectories(file.getParent());
                Files.write(file, data);
                return "/storage/" + objectKey;
            } catch (Exception e) {
                log.error("Local storage failed", e);
                return null;
            }
        }
    }
}
