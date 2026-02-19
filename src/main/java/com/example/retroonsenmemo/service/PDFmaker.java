package com.example.retroonsenmemo.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.stereotype.Service;

import com.example.retroonsenmemo.model.OnsenMemo;
import com.example.retroonsenmemo.repository.OnsenRepository;

@Service
public class PDFmaker {

    private final OnsenRepository repository;

    public PDFmaker(OnsenRepository repository) {
        this.repository = repository;
    }

    /**
     * 選択した温泉リストをPDFに出力（左揃え・改ページなし・公式サイトリンク付き）
     */
    public void generateSelectedOnsenList(OutputStream out, List<Long> onsenIds) throws IOException {
        try (PDDocument document = new PDDocument()) {

            // 日本語フォント読み込み
            InputStream fontStream = getClass().getResourceAsStream("/fonts/NotoSansJP-VariableFont_wght.ttf");
            PDType0Font jpFont = PDType0Font.load(document, fontStream);

            
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                final float fontSize = 14f;
                final float leading = 25f;

                content.beginText();
                content.setFont(jpFont, fontSize);
                content.setLeading(leading);
                content.newLineAtOffset(80f, 700f); // 左揃えの開始位置

                for (Long id : onsenIds) {
                    OnsenMemo onsen = repository.findById(id).orElse(null);
                    if (onsen == null) continue;
                    content.showText("♨湯けむりの記憶♨");
                    content.newLine();
                    content.showText("温泉名: " + safe(onsen.getName(), "不明"));
                    content.newLine();
                    content.showText("場所: " + safe(onsen.getLocation(), "不明"));
                    content.newLine();
                    content.showText("感想: " + safe(onsen.getComment(), "なし"));
                    content.newLine();
                    content.showText("近くの山: " + safe(onsen.getMountain(), "なし"));
                    content.newLine();
                    content.showText("評価: " + (onsen.getRating() != null ? onsen.getRating().toString() : "評価なし"));
                    content.newLine();
                    content.showText("公式サイト: " + safe(onsen.getUrl(), "なし"));
                    content.newLine();
                    content.newLine(); // 温泉ごとの余白
                }

                content.endText();
            }

            document.save(out);
            out.flush();
        } catch (Exception e) {
            System.err.println("PDF生成中にエラー: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static String safe(String value, String fallback) {
        return (value == null || value.isEmpty()) ? fallback : value;
    }
}