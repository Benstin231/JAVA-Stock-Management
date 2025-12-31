package yzu.sweetshop.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import yzu.sweetshop.dto.response.StockResponse;
import yzu.sweetshop.service.StockService;    // 整合 Service B
import yzu.sweetshop.service.WarningService; // 你的 Service C
import java.util.List;

@RestController
@RequestMapping("/api/warnings")
@RequiredArgsConstructor
public class WarningController {

    private final StockService stockService;
    private final WarningService warningService;

    // 1. 符合規格：GET /api/warnings/low-stock
    @GetMapping("/low-stock")
    public List<StockResponse> getLowStock() {
        return warningService.checkLowStock(stockService.getAllStocks());
    }

    // 2. 符合規格：GET /api/warnings/expiry
    @GetMapping("/expiry")
    public List<StockResponse> getExpiry() {
        return warningService.checkExpiredOrNearlyExpired(stockService.getAllStocks());
    }
    
    
    // 2-1. 符合規格：GET /api/warnings/deadline
    @GetMapping("/deadline")
    public List<StockResponse> getExpired() {
        return warningService.checkExpired(stockService.getAllStocks());
    }

    // 3. 符合規格：POST /api/warnings/notify (發送預警 Email)
    @PostMapping("/notify")
    public String notifyWarning(@RequestParam String targetEmail) {
        List<StockResponse> allStocks = stockService.getAllStocks();
        List<StockResponse> lowStock = warningService.checkLowStock(allStocks);
        List<StockResponse> expired = warningService.checkExpiredOrNearlyExpired(allStocks);

        // 使用 StringBuilder 產出專業表格 (String Process 技術)
        StringBuilder html = new StringBuilder();
        html.append("<div style='border: 2px solid #FFC0CB; padding: 20px;'>");
        html.append("<h2 style='color: #FF69B4;'>🧁 Sweetshop 庫存與效期預警報表</h2>");

        // 低庫存表格
        html.append("<h3>🚨 低庫存警告</h3><table border='1' style='border-collapse: collapse; width: 100%;'>");
        html.append("<tr style='background-color: #FFF0F5;'><th>產品</th><th>庫存</th></tr>");
        for (StockResponse s : lowStock) {
            html.append("<tr><td>").append(s.getName()).append("</td><td>").append(s.getStock()).append("</td></tr>");
        }
        html.append("</table>");

        // 即期品表格
        html.append("<h3>⏳ 即期/過期商品</h3><table border='1' style='border-collapse: collapse; width: 100%;'>");
        html.append("<tr style='background-color: #EBF5FB;'><th>產品</th><th>到期日</th></tr>");
        for (StockResponse s : expired) {
            html.append("<tr><td>").append(s.getName()).append("</td><td style='color: red;'>").append(s.getExpireDate()).append("</td></tr>");
        }
        html.append("</table></div>");

        warningService.sendHtmlEmail(targetEmail, "🚨 Sweetshop 系統預警報告", html.toString());
        return "預警通知已寄送至：" + targetEmail + " (整合自 Service B 庫存數據)";
    }
	    


}