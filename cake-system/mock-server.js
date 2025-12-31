const express = require('express');
const cors = require('cors');
const { GoogleGenerativeAI } = require("@google/generative-ai");
const axios = require('axios'); 

const app = express();
const port = 3000;

app.use(cors());
app.use(express.json());
app.use(express.static('public'));

// ==========================================
// ★ Java 後端設定
// ==========================================
const JAVA_API_BASE = "http://localhost:8080/api";

// ==========================================
// ★ Google Gemini API 設定
// ==========================================
const API_KEY = "AIzaSyDOPa1z4mWeKsya4wkZRkZL41XDnHnbECo"; 
const genAI = new GoogleGenerativeAI(API_KEY);
const model = genAI.getGenerativeModel({ 
    model: "gemini-flash-latest",
    generationConfig: { responseMimeType: "application/json" }
});

// =================================================================
// ★ Service A: 商品管理 (Cakes)
// =================================================================

app.get('/api/cakes', async (req, res) => {
    try {
        const response = await axios.get(`${JAVA_API_BASE}/cakes`);
        // ★ 修正重點：確保讀取自 Java 的 expireDate 被正確傳遞給前端，
        // 不再重新命名為 expiryDate，保持欄位一致性以支援過期日期測試。
        const formattedCakes = response.data.map(cake => ({
            id: cake.id,
            name: cake.name,
            price: cake.price,
            image: cake.image || "beecream.jpg", 
            onsale: cake.isAvailable,
            expireDate: cake.expireDate, 
            stock: cake.stock 
        }));
        res.json(formattedCakes);
    } catch (error) {
        console.error("Java 連線失敗 (Get Cakes):", error.message);
        res.status(500).json({ error: "無法連接後端" });
    }
});

app.get('/api/cakes/:id', async (req, res) => {
    try {
        const response = await axios.get(`${JAVA_API_BASE}/cakes/${req.params.id}`);
        const cake = response.data;
        cake.image = cake.image || "beecream.jpg";
        res.json(cake);
    } catch (e) { res.status(404).json({error: "Not Found"}); }
});

app.post('/api/cakes', async (req, res) => {
    try {
        const payload = { ...req.body, image: req.body.image || "beecream.jpg" };
        const cakeResponse = await axios.post(`${JAVA_API_BASE}/cakes`, payload);
        const newCake = cakeResponse.data;
        const newId = newCake.id;

        const initialStock = parseInt(req.body.stock) || 0;
        if (initialStock > 0) {
            const stockPayload = {
                items: [{ productId: newId, quantity: initialStock, note: "新商品上架初始化" }]
            };
            await axios.post(`${JAVA_API_BASE}/stocks/inbound`, stockPayload);
        }
        res.status(201).json({ ...newCake, stock: initialStock });
    } catch (error) {
        res.status(500).json({ error: "建立商品或庫存失敗" });
    }
});

app.put('/api/cakes/:id', async (req, res) => {
    try {
        // ★ 修改點：此處不對日期做任何驗證，直接將前端傳入的 expireDate 轉發給 Java 後端
        const response = await axios.put(`${JAVA_API_BASE}/cakes/${req.params.id}`, req.body);
        res.json(response.data);
    } catch (e) { 
        console.error("更新失敗:", e.response ? e.response.data : e.message);
        res.status(500).json({error: "Update failed"}); 
    }
});

app.delete('/api/cakes/:id', async (req, res) => {
    try {
        await axios.delete(`${JAVA_API_BASE}/cakes/${req.params.id}`);
        res.json({ success: true });
    } catch (e) { res.status(500).json({error: "Delete failed"}); }
});


// =================================================================
// ★ Service B: 庫存管理 (Stocks)
// =================================================================

app.get('/api/stocks/:id', async (req, res) => { 
    try {
        const response = await axios.get(`${JAVA_API_BASE}/stocks/${req.params.id}`);
        const data = response.data;
        res.json({ productId: data.productId, quantity: data.stock, history: [] }); 
    } catch (error) { res.status(500).json({ error: "Fetch failed" }); }
});

app.post('/api/stocks/inbound', async (req, res) => { 
    try {
        const { productId, amount, note } = req.body; 
        const javaPayload = { items: [{ productId: parseInt(productId), quantity: parseInt(amount), note: note || "後台手動入庫" }] };
        const response = await axios.post(`${JAVA_API_BASE}/stocks/inbound`, javaPayload);
        const result = response.data.results[0];
        if(result.status === "SUCCESS") res.json({ message: "入庫成功", currentStock: result.newStock });
        else res.status(400).json({ error: result.message });
    } catch (error) { res.status(500).json({ error: error.message }); }
});

app.post('/api/stocks/outbound', async (req, res) => { 
    try {
        const { productId, amount, note } = req.body; 
        const javaPayload = { items: [{ productId: parseInt(productId), quantity: parseInt(amount), note: note || "後台手動出庫" }] };
        const response = await axios.post(`${JAVA_API_BASE}/stocks/outbound`, javaPayload);
        const result = response.data.results[0];
        if(result.status === "SUCCESS") res.json({ message: "出庫成功", currentStock: result.newStock });
        else res.status(400).json({ error: result.message });
    } catch (error) { res.status(500).json({ error: error.message }); }
});

app.put('/api/stocks/:id', async (req, res) => {
    try {
        const response = await axios.put(`${JAVA_API_BASE}/stocks/${req.params.id}?stock=${req.body.quantity}`);
        res.json({ message: "盤點成功", currentStock: response.data.stock });
    } catch (error) { res.status(500).json({ error: "Adjustment failed" }); }
});

app.get('/api/stocks/exchange-rates', async (req, res) => {
    try {
        const response = await axios.get(`${JAVA_API_BASE}/stocks/exchange-rates`);
        res.json(response.data); 
    } catch (error) {
        res.json([
            { currency: "TWD", rate: 1.0, description: "新台幣 (系統離線)" },
            { currency: "USD", rate: 0.032, description: "美金 (備用)" }
        ]);
    }
});

app.get('/api/stocks/valuation', async (req, res) => {
    try {
        const response = await axios.get(`${JAVA_API_BASE}/stocks/valuation`);
        const valuationData = response.data;
        let cakeImages = {};
        try {
            const cakeRes = await axios.get(`${JAVA_API_BASE}/cakes`);
            cakeRes.data.forEach(c => { cakeImages[c.id] = c.image || "beecream.jpg"; });
        } catch(e) {}
        const products = valuationData.products.map(p => ({
            id: p.productId, name: p.name, price: p.price, quantity: p.stock, totalTWD: p.totalValue, image: cakeImages[p.productId] || "beecream.jpg"
        }));
        res.json(products);
    } catch (error) { res.status(500).json([]); }
});

// ==========================================
// ★ Service C: 警示系統 (已修改：串接 Java 並動態計算)
// ==========================================
let lowStockThreshold = 5;
app.post('/api/warnings/thresholds', (req, res) => {
    lowStockThreshold = req.body.threshold;
    res.json({ message: "Updated" });
});

app.get('/api/warnings/low-stock', async (req, res) => {
    try {
        const response = await axios.get(`${JAVA_API_BASE}/cakes`);
        const lowStockCakes = response.data
            .filter(c => c.stock < lowStockThreshold)
            .map(c => ({ 
                cake: { ...c, image: c.image || "beecream.jpg" }, 
                quantity: c.stock,
                warningTime: new Date().toLocaleTimeString('zh-TW', { hour12: false, hour: '2-digit', minute: '2-digit' })
            }));
        res.json(lowStockCakes);
    } catch (e) { res.json([]); }
});

app.get('/api/warnings/expiry', async (req, res) => { 
    try {
        // 1. 從 Java 獲取最新蛋糕資料
        const response = await axios.get(`${JAVA_API_BASE}/cakes`);
        const cakes = response.data;

        const today = new Date();
        today.setHours(0, 0, 0, 0);

        const result = { soon: [], expired: [] };

        cakes.forEach(cake => {
            if (!cake.expireDate) return;

            const expireDate = new Date(cake.expireDate);
            expireDate.setHours(0, 0, 0, 0);

            // 2. 計算剩餘天數
            const diffTime = expireDate - today;
            const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));

            const cakeInfo = {
                cake: { 
                    id: cake.id, 
                    name: cake.name, 
                    image: cake.image || "beecream.jpg" 
                },
                quantity: cake.stock,
                expiryDate: cake.expireDate,
                diffDays: diffDays,
                warningTime: new Date().toLocaleDateString('zh-TW')
            };

            // 3. 根據天數分配到「過期」或「即期」
            if (diffDays < 0) {
                result.expired.push(cakeInfo);
            } else if (diffDays <= 3) { // 3天內到期算即期
                result.soon.push(cakeInfo);
            }
        });

        res.json(result);
    } catch (error) {
        console.error("即期檢查失敗:", error.message);
        res.json({ soon: [], expired: [] }); 
    }
});

app.post('/api/warnings/notify', (req, res) => { res.json({ message: "Notification sent" }); });


// =================================================================
// ★ AI 情緒蛋糕 API (修正：加入產圖與整合小遊戲參數)
// =================================================================
app.post('/api/mood-cake', async (req, res) => {
    try {
        // 1. 接收前端參數 (包含小遊戲的選擇)
        const { mood, base, filling, decoration } = req.body;
        console.log("🎂 收到 AI 蛋糕請求:", { mood, base, filling, decoration });
        
        if (!mood) return res.status(400).json({ error: "請提供心情描述" });

        // 2. 更新 Prompt，讓 AI 考慮配方並產出生圖指令
        const prompt = `
            你是專業的甜點創意師。
            使用者現在的心情是：「${mood}」。
            指定的蛋糕配方：基底是 ${base || '戚風'}、內餡是 ${filling || '鮮奶油'}、裝飾是 ${decoration || '水果'}。

            請設計一款專屬蛋糕。回傳純 JSON 格式，不要包含 Markdown 標記，格式如下：
            {
                "name": "蛋糕名稱 (創意一點)",
                "description": "20字以內的感性描述",
                "color": "代表色的 HEX 碼 (如 #FFC0CB)",
                "base": "${base || '戚風'}",
                "fillings": "${filling || '鮮奶油'}",
                "decoration": "${decoration || '水果'}",
                "imagePrompt": "針對此蛋糕的英文專業攝影描述，包含燈光與背景，用英文描述"
            }
        `;

        const result = await model.generateContent(prompt);
        const responseText = result.response.text();
        
        // 3. 解析 JSON 資料
        const jsonStr = responseText.replace(/```json/g, '').replace(/```/g, '').trim();
        const cakeData = JSON.parse(jsonStr);

        // 4. ★ 關鍵步驟：生成圖片 URL (串接 Pollinations AI)
        const safePrompt = encodeURIComponent(`professional food photography, gourmet cake, ${cakeData.imagePrompt}, soft natural lighting, high resolution`);
        const seed = Math.floor(Math.random() * 9999); 
        cakeData.imageUrl = `https://image.pollinations.ai/prompt/${safePrompt}?width=800&height=800&nologo=true&seed=${seed}&model=flux`;

        console.log("✅ AI 生成成功:", cakeData.name);
        res.json({ success: true, data: cakeData });

    } catch (error) {
        console.error("❌ AI 生成失敗:", error);
        res.status(500).json({ success: false, error: "AI 服務暫時無法使用。" });
    }
});

// 啟動伺服器
app.listen(port, () => {
    console.log(`★ ========================================== ★`);
    console.log(`★ 全端串接伺服器啟動: http://localhost:${port}`);
    console.log(`★ 目標 Java 後端位址: ${JAVA_API_BASE}`);
    console.log(`★ ========================================== ★`);
});