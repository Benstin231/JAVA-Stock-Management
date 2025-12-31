// check_models.js
const { GoogleGenerativeAI } = require("@google/generative-ai");

// 這是你剛剛截圖中的 Key
const API_KEY = "AIzaSyB0pz4Ma4Spik4UkZrafh1yTgHugTJkTu0";

const genAI = new GoogleGenerativeAI(API_KEY);

async function check() {
  try {
    console.log("正在詢問 Google...");
    // 取得所有可用模型列表
    const result = await genAI.getGenerativeModel({ model: "gemini-pro" }).apiKey; 
    // 上面這行只是測試連線，下面才是真的列出模型
    
    // 這裡我們直接呼叫底層 API 來列出模型
    const response = await fetch(`https://generativelanguage.googleapis.com/v1beta/models?key=${API_KEY}`);
    const data = await response.json();

    if (data.error) {
        console.error("❌ 帳號檢查失敗！原因：", data.error.message);
        console.log("💡 解決辦法：請看下方的「如何開通 API」教學。");
    } else {
        console.log("✅ 你的帳號可以使用的模型有：");
        data.models.forEach(m => console.log(` - ${m.name.replace('models/', '')}`));
        console.log("\n請把上面列表中的其中一個名字，填回 mock-server.js 裡！");
    }
  } catch (error) {
    console.error("連線錯誤：", error);
  }
}

check();