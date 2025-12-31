package yzu.sweetshop.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import yzu.sweetshop.dto.response.StockResponse;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Slf4j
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
    /**
     * 非同步發送 HTML 郵件，支援錯誤追蹤
     * @return CompletableFuture 用於追蹤發送狀態
     */
    @Async
    public CompletableFuture<Boolean> sendHtmlEmail(String toEmail, String subject, String htmlBody) {
        try {
            log.info("開始發送郵件至: {}, 主題: {}", toEmail, subject);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
            log.info("郵件發送成功至: {}", toEmail);
            return CompletableFuture.completedFuture(true);
        } catch (MessagingException e) {
            log.error("郵件發送失敗至: {}, 原因: {}", toEmail, e.getMessage(), e);
            return CompletableFuture.completedFuture(false);
        } catch (Exception e) {
            log.error("郵件發送發生未預期錯誤至: {}, 原因: {}", toEmail, e.getMessage(), e);
            return CompletableFuture.completedFuture(false);
        }
    }
}