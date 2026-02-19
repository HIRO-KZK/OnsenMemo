package com.example.onsenmemo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.example.retroonsenmemo.model.OnsenMemo;

import jakarta.mail.internet.MimeMessage;

@Service
public class MailService {

    @Autowired
    private JavaMailSender mailSender;

    public boolean sendSingleOnsen(String toEmail, OnsenMemo onsen) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");

            String body = """
                <h2>♨️ お勧めの温泉</h2>
                <p>
                <strong>温泉名:</strong> %s<br>
                <strong>場所:</strong> %s<br>
                <strong>感想:</strong> %s<br>
                <strong>山:</strong> %s<br>
                <strong>評価:</strong> %s / 5<br>
                <strong>URL:</strong> %s
                </p>
                """.formatted(
                onsen.getName(),
                onsen.getLocation(),
                onsen.getComment(),
                onsen.getMountain() != null ? onsen.getMountain() : "山なし",
                onsen.getRating(),
                onsen.getUrl() != null ? onsen.getUrl() : "公式サイトなし"
            );

            helper.setTo(toEmail);
            helper.setSubject("温泉メモ帳の記録");
            helper.setText(body, true); // HTML形式

            mailSender.send(message);
            System.out.println("メール送信成功しました");
            return true;

        } catch (Exception e) {
            System.err.println("メール送信失敗: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}