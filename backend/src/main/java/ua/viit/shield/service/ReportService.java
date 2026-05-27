package ua.viit.shield.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ua.viit.shield.model.Assessment;
import ua.viit.shield.model.AssessmentItem;
import ua.viit.shield.model.enums.ResilienceLevel;
import ua.viit.shield.repository.AssessmentRepository;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReportService {

    private final AssessmentRepository assessmentRepository;
    private final SecurityHelper sec;
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private static final DeviceRgb GOLD = new DeviceRgb(0xF3, 0x92, 0x00);
    private static final DeviceRgb MUNDIR = new DeviceRgb(0x4D, 0x46, 0x34);
    private static final DeviceRgb DARK = new DeviceRgb(0x1e, 0x1c, 0x12);
    private static final DeviceRgb GREEN = new DeviceRgb(0x4C, 0xAF, 0x50);
    private static final DeviceRgb RED = new DeviceRgb(0xE5, 0x39, 0x35);

    @Transactional(readOnly = true)
    public byte[] generate(Long systemId, Long assessmentId) {
        sec.ownedSystem(systemId);
        Assessment a = assessmentRepository.findById(assessmentId)
                .filter(x -> x.getSystem().getId().equals(systemId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Оцінювання не знайдено"));

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PdfWriter writer = new PdfWriter(baos);
             PdfDocument pdf = new PdfDocument(writer);
             Document doc = new Document(pdf, PageSize.A4)) {

            PdfFont font = loadFont();
            PdfFont bold = loadBoldFont();
            doc.setFont(font);
            doc.setMargins(40, 40, 40, 40);

            renderTitle(doc, a, bold, font);
            renderOverall(doc, a, bold, font);
            renderMetricsTable(doc, a, bold, font);
            renderMetricDetails(doc, a, bold, font);
            renderRecommendations(doc, a, bold, font);
            renderConclusion(doc, a, bold, font);

        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "PDF generation failed: " + e.getMessage());
        }
        return baos.toByteArray();
    }

    private void renderTitle(Document doc, Assessment a, PdfFont bold, PdfFont font) {
        Paragraph title = new Paragraph("SHIELD")
                .setFont(bold).setFontSize(28).setFontColor(GOLD)
                .setTextAlignment(TextAlignment.CENTER);
        doc.add(title);

        Paragraph subtitle = new Paragraph("Звіт оцінювання стійкості схеми керування доступом")
                .setFont(bold).setFontSize(16).setFontColor(MUNDIR)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(30);
        doc.add(subtitle);

        Table info = new Table(UnitValue.createPercentArray(new float[]{1, 2}))
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(20);
        addRow(info, "Інформаційна система:", a.getSystem().getName(), bold, font);
        addRow(info, "Модель доступу:", a.getSystem().getModelType().name(), bold, font);
        addRow(info, "Дата оцінювання:", a.getCreatedAt().format(FMT), bold, font);
        addRow(info, "Аналітик:",
                a.getCreatedBy() == null ? "—" : a.getCreatedBy().getFullName(), bold, font);
        doc.add(info);
    }

    private void renderOverall(Document doc, Assessment a, PdfFont bold, PdfFont font) {
        doc.add(new Paragraph("1. Загальна оцінка")
                .setFont(bold).setFontSize(14).setFontColor(MUNDIR).setMarginTop(15));

        DeviceRgb levelColor = switch (a.getResilienceLevel()) {
            case HIGH -> GREEN;
            case MEDIUM -> GOLD;
            case LOW -> RED;
        };
        String levelText = switch (a.getResilienceLevel()) {
            case HIGH -> "ВИСОКИЙ";
            case MEDIUM -> "СЕРЕДНІЙ";
            case LOW -> "НИЗЬКИЙ";
        };

        Paragraph score = new Paragraph()
                .add(new Text(String.format("Score: %.2f / 100", a.getOverallScore()))
                        .setFont(bold).setFontSize(20))
                .setMarginTop(10);
        doc.add(score);

        Paragraph level = new Paragraph()
                .add(new Text("Рівень стійкості: ").setFont(font).setFontSize(12))
                .add(new Text(levelText).setFont(bold).setFontSize(14).setFontColor(levelColor))
                .setMarginBottom(15);
        doc.add(level);
    }

    private void renderMetricsTable(Document doc, Assessment a, PdfFont bold, PdfFont font) {
        doc.add(new Paragraph("Зведена таблиця метрик")
                .setFont(bold).setFontSize(12).setFontColor(MUNDIR));

        Table t = new Table(UnitValue.createPercentArray(new float[]{1, 4, 2, 2, 2}))
                .setWidth(UnitValue.createPercentValue(100));
        addHeader(t, bold, "Код", "Назва", "Сирий", "Вага", "Штраф");

        for (AssessmentItem it : sortedItems(a)) {
            t.addCell(cell(it.getMetricCode(), font));
            t.addCell(cell(it.getMetricName(), font));
            t.addCell(cell(String.format("%.3f", it.getRawValue()), font));
            t.addCell(cell(String.format("%.2f", it.getWeight()), font));
            t.addCell(cell(String.format("%.2f", it.getScore()), font));
        }
        doc.add(t);
    }

    private void renderMetricDetails(Document doc, Assessment a, PdfFont bold, PdfFont font) {
        doc.add(new Paragraph("2. Детальний аналіз метрик")
                .setFont(bold).setFontSize(14).setFontColor(MUNDIR).setMarginTop(20));

        for (AssessmentItem it : sortedItems(a)) {
            doc.add(new Paragraph(it.getMetricCode() + ". " + it.getMetricName())
                    .setFont(bold).setFontSize(12).setFontColor(GOLD).setMarginTop(10));
            doc.add(new Paragraph(metricDescription(it.getMetricCode())).setFont(font).setFontSize(10));
            doc.add(new Paragraph(
                    String.format("Сире значення: %.3f   |   Вага: %.2f   |   Штраф: %.2f",
                            it.getRawValue(), it.getWeight(), it.getScore()))
                    .setFont(font).setFontSize(10));

            String detailsText = formatDetails(it.getDetails());
            if (!detailsText.isBlank()) {
                doc.add(new Paragraph("Деталі:").setFont(bold).setFontSize(10).setMarginTop(4));
                doc.add(new Paragraph(detailsText).setFont(font).setFontSize(9).setFontColor(ColorConstants.DARK_GRAY));
            }
        }
    }

    private void renderRecommendations(Document doc, Assessment a, PdfFont bold, PdfFont font) {
        doc.add(new Paragraph("3. Рекомендації")
                .setFont(bold).setFontSize(14).setFontColor(MUNDIR).setMarginTop(20));

        boolean any = false;
        for (AssessmentItem it : sortedItems(a)) {
            String rec = recommendationFor(it);
            if (rec != null) {
                doc.add(new Paragraph("• " + rec).setFont(font).setFontSize(11));
                any = true;
            }
        }
        if (!any) {
            doc.add(new Paragraph("Слабких місць не виявлено. Поточний стан схеми керування доступом є задовільним.")
                    .setFont(font).setFontSize(11));
        }
    }

    private void renderConclusion(Document doc, Assessment a, PdfFont bold, PdfFont font) {
        doc.add(new Paragraph("4. Висновок")
                .setFont(bold).setFontSize(14).setFontColor(MUNDIR).setMarginTop(20));
        doc.add(new Paragraph(conclusionText(a.getResilienceLevel(), a.getOverallScore()))
                .setFont(font).setFontSize(11));
    }

    private String conclusionText(ResilienceLevel level, double score) {
        return switch (level) {
            case HIGH -> "Загальна оцінка стійкості схеми керування доступом — " + String.format("%.2f", score)
                    + " балів. Схема демонструє ВИСОКУ стійкість до типових загроз, пов'язаних з надмірністю прав, "
                    + "ескалацією привілеїв та порушенням принципу розподілу обов'язків. Рекомендується підтримувати "
                    + "поточний стан та проводити регулярний аудит.";
            case MEDIUM -> "Загальна оцінка стійкості — " + String.format("%.2f", score)
                    + " балів. Стійкість схеми є СЕРЕДНЬОЮ. Виявлено окремі слабкі місця, які потребують уваги. "
                    + "Рекомендується усунути проблеми, перелічені в розділі рекомендацій, для підвищення рівня захисту.";
            case LOW -> "Загальна оцінка стійкості — " + String.format("%.2f", score)
                    + " балів. Стійкість схеми НИЗЬКА. Виявлено суттєві недоліки, які створюють реальні ризики "
                    + "несанкціонованого доступу та ескалації привілеїв. Необхідно негайно вжити заходів за всіма "
                    + "напрямами, перелічених у розділі рекомендацій.";
        };
    }

    private String recommendationFor(AssessmentItem it) {
        double v = it.getRawValue();
        return switch (it.getMetricCode()) {
            case "M1" -> v > 0.30 ? "Рекомендується провести аудит та видалити надлишкові права ADMIN/DELETE" : null;
            case "M2" -> v > 2.0 ? "Виявлено ланцюжки ескалації — рекомендується переглянути ієрархію ролей" : null;
            case "M3" -> v > 0.0 ? "Виявлено порушення принципу розподілу обов'язків — усунути конфліктні права" : null;
            case "M4" -> v > 0.30 ? "Забагато суб'єктів мають доступ до критичних ресурсів — переглянути" : null;
            case "M5" -> v > 3.0 ? "Суб'єкти мають надлишкові права — застосувати принцип мінімальних привілеїв" : null;
            case "M6" -> v > 0.20 ? "Забагато суб'єктів з правами ADMIN — обмежити коло адміністраторів" : null;
            default -> null;
        };
    }

    private String metricDescription(String code) {
        return switch (code) {
            case "M1" -> "Вимірює частку прав ADMIN/DELETE у загальній кількості наданих прав. Висока частка свідчить про надмірність привілеїв.";
            case "M2" -> "Глибина ланцюжка ролей, через який USER може отримати ADMIN-доступ до ресурсу.";
            case "M3" -> "Кількість суб'єктів які одночасно мають обидва права з несумісної SoD-пари.";
            case "M4" -> "Частка USER-суб'єктів, що мають прямий або транзитивний доступ до CRITICAL ресурсів.";
            case "M5" -> "Середнє відхилення кількості наданих прав на одного суб'єкта від ідеалу (2 дії).";
            case "M6" -> "Частка суб'єктів, що мають хоча б одне ADMIN право.";
            default -> "";
        };
    }

    private String formatDetails(String json) {
        if (json == null || json.isBlank()) return "";
        try {
            Map<String, Object> data = MAPPER.readValue(json, new TypeReference<>() {});
            StringBuilder sb = new StringBuilder();
            for (var e : data.entrySet()) {
                sb.append(e.getKey()).append(": ").append(formatValue(e.getValue())).append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            return json;
        }
    }

    private String formatValue(Object v) {
        if (v == null) return "—";
        if (v instanceof List<?> l) {
            if (l.isEmpty()) return "—";
            return l.toString();
        }
        return String.valueOf(v);
    }

    private List<AssessmentItem> sortedItems(Assessment a) {
        return a.getItems().stream()
                .sorted((x, y) -> x.getMetricCode().compareTo(y.getMetricCode()))
                .toList();
    }

    private void addRow(Table t, String label, String value, PdfFont bold, PdfFont font) {
        Cell labelCell = new Cell().add(new Paragraph(label).setFont(bold))
                .setBackgroundColor(new DeviceRgb(0xF5, 0xF0, 0xE8))
                .setBorder(new SolidBorder(MUNDIR, 0.5f));
        Cell valueCell = new Cell().add(new Paragraph(value == null ? "—" : value).setFont(font))
                .setBorder(new SolidBorder(MUNDIR, 0.5f));
        t.addCell(labelCell);
        t.addCell(valueCell);
    }

    private void addHeader(Table t, PdfFont bold, String... cols) {
        for (String c : cols) {
            Cell cell = new Cell().add(new Paragraph(c).setFont(bold).setFontColor(ColorConstants.WHITE))
                    .setBackgroundColor(MUNDIR)
                    .setHorizontalAlignment(HorizontalAlignment.CENTER);
            t.addHeaderCell(cell);
        }
    }

    private Cell cell(String text, PdfFont font) {
        return new Cell().add(new Paragraph(text).setFont(font).setFontSize(10));
    }

    private PdfFont loadFont() throws IOException {
        return loadTtf("/fonts/DejaVuSans.ttf",
                "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
                "/usr/share/fonts/TTF/DejaVuSans.ttf",
                "/usr/share/fonts/dejavu/DejaVuSans.ttf");
    }

    private PdfFont loadBoldFont() throws IOException {
        return loadTtf("/fonts/DejaVuSans-Bold.ttf",
                "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
                "/usr/share/fonts/TTF/DejaVuSans-Bold.ttf",
                "/usr/share/fonts/dejavu/DejaVuSans-Bold.ttf");
    }

    private PdfFont loadTtf(String classpath, String... systemPaths) throws IOException {
        try (InputStream is = ReportService.class.getResourceAsStream(classpath)) {
            if (is != null) {
                byte[] bytes = is.readAllBytes();
                return PdfFontFactory.createFont(bytes, PdfEncodings.IDENTITY_H,
                        PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);
            }
        }
        for (String p : systemPaths) {
            try {
                Path path = Path.of(p);
                if (Files.exists(path)) {
                    return PdfFontFactory.createFont(Files.readAllBytes(path),
                            PdfEncodings.IDENTITY_H, PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);
                }
            } catch (Exception ignored) {}
        }
        log.warn("Cyrillic-capable TTF font not found, falling back to Helvetica (text may be unreadable)");
        return PdfFontFactory.createFont();
    }
}
