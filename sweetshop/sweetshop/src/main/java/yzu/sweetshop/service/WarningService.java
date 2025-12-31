package yzu.sweetshop.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async; // 關鍵技術：多執行緒
import org.springframework.stereotype.Service;
import yzu.sweetshop.dto.response.StockResponse;
import jakarta.mail.internet.MimeMessage;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WarningService {

    @Autowired
    private JavaMailSender mailSender;

    // 邏輯 1：檢查低庫存 (依規格圖 GET /api/warnings/low-stock)
    public List<StockResponse> checkLowStock(List<StockResponse> stocks) {
        return stocks.stream()
                .filter(s -> s.getStock() <= 5) // 門檻設為 5
                .collect(Collectors.toList());
    }

    // 邏輯 2：檢查即期品 (依規格圖 GET /api/warnings/expiry)
    public List<StockResponse> checkExpiredOrNearlyExpired(List<StockResponse> stocks) {
        LocalDate today = LocalDate.now();

        return stocks.stream()
                .filter(s -> {
                    LocalDate expiry = s.getExpireDate();
                    if (expiry == null) {
                        return false;
                    }
                    return expiry.isBefore(today) || ChronoUnit.DAYS.between(today, expiry) <= 30;
                })
                .collect(Collectors.toList());
    }
    
    // 邏輯 3：檢查過期品 (依規格圖 GET /api/warnings/deadline)
    public List<StockResponse> checkExpired(List<StockResponse> stocks) {
        LocalDate today = LocalDate.now();

        return stocks.stream()
                .filter(s -> {
                    LocalDate expiry = s.getExpireDate();
                    if (expiry == null) {
                        return false;
                    }
                    return expiry.isBefore(today) || ChronoUnit.DAYS.between(today, expiry) <= 0;
                })
                .collect(Collectors.toList());
    }
    // 技術亮點：非同步發送 HTML 郵件
    @Async 
    public void sendHtmlEmail(String toEmail, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}