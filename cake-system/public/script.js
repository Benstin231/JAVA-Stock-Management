// =========================================
// 1. ★ 全域特效 (保持不動) ★
// =========================================
document.addEventListener('mousemove', function(e) {
    if (Math.random() > 0.15) return; 
    const star = document.createElement('div');
    star.className = 'cursor-star';
    star.innerHTML = '✨'; 
    star.style.left = e.clientX + 'px';
    star.style.top = e.clientY + 'px';
    star.style.transform = `rotate(${Math.random() * 360}deg)`;
    document.body.appendChild(star);
    setTimeout(() => { star.remove(); }, 800);
});

function createBurst(x, y) {
    const starCount = 15;
    const colors = ['#ffb6c1', '#ffffff'];
    for (let i = 0; i < starCount; i++) {
        const star = document.createElement('div');
        star.className = 'burst-star';
        star.innerHTML = i % 2 === 0 ? '⭐' : '✨'; 
        star.style.color = colors[Math.floor(Math.random() * colors.length)];
        const angle = Math.random() * Math.PI * 2;
        const distance = 50 + Math.random() * 120; 
        star.style.setProperty('--tx', Math.cos(angle) * distance + 'px');
        star.style.setProperty('--ty', Math.sin(angle) * distance + 'px');
        star.style.left = x + 'px';
        star.style.top = y + 'px';
        document.body.appendChild(star);
        setTimeout(() => star.remove(), 800);
    }
}

// =========================================
// 2. 頁面初始化導航
// =========================================
document.addEventListener('DOMContentLoaded', () => {
    const cakeTable = document.getElementById('cakeListBody');
    const stockTable = document.getElementById('stockListBody');
    const rateTable = document.getElementById('rateListBody'); 
    const warningTabs = document.querySelector('.warning-tabs');

    if (cakeTable) loadProductPage();
    else if (stockTable) loadStockPage();
    else if (rateTable) loadRatePage(); 
    else if (warningTabs) loadWarningPage();

    const searchInput = document.querySelector('.search-input');
    if (searchInput) {
        searchInput.addEventListener('input', function(e) {
            const keyword = e.target.value.toLowerCase();
            const rows = document.querySelectorAll('.data-table tbody tr');
            rows.forEach(row => {
                row.style.display = row.innerText.toLowerCase().includes(keyword) ? '' : 'none';
            });
        });
    }

    document.addEventListener('click', (e) => {
        if (e.target.tagName === 'BUTTON' || e.target.classList.contains('menu-item')) {
            createBurst(e.clientX, e.clientY);
        }
    });
});

// =========================================
// 3. ★ Service A：商品管理
// =========================================
async function loadProductPage() {
    try {
        const res = await fetch('/api/cakes'); 
        const cakes = await res.json();
        const tbody = document.getElementById('cakeListBody');
        if (!tbody) return;

        tbody.innerHTML = cakes.map(cake => `
            <tr>
                <td>
                    <img src="/images/${cake.image}" class="cake-img" 
                         onerror="this.onerror=null; this.src='/images/beecream.jpg';"
                         onclick="zoomImage(this.src, '${cake.name}')">
                </td>
                <td>M00${cake.id}</td>
                <td>${cake.name}</td>
                <td>$${cake.price}</td>
                <td>
                    <input type="checkbox" ${cake.onsale ? 'checked' : ''} onchange="updateOnSale(${cake.id}, this.checked)">
                </td>
                <td><button class="btn btn-show" onclick="openDetailModal('${cake.name}', ${cake.price}, '${cake.image}', ${cake.id})">顯示</button></td>
                <td>
                    <button class="btn btn-edit" onclick="openEditModal(${cake.id}, '${cake.name}', ${cake.price}, ${cake.stock || 0}, '${cake.expireDate}', '${cake.image}')">修改</button>
                    <button class="btn btn-del" onclick="deleteCake(${cake.id})">刪除</button>
                </td>
                <td>${cake.expireDate || '2026-01-01'}</td>
            </tr>
        `).join('');
    } catch (error) {
        console.error("載入商品失敗:", error);
    }
}

async function updateOnSale(id, isChecked) {
    try {
        await fetch(`/api/cakes/${id}`, { 
            method: 'PUT', 
            headers: {'Content-Type':'application/json'}, 
            body: JSON.stringify({onsale: isChecked}) 
        });
    } catch(e) { console.error("更新狀態失敗"); }
}

async function deleteCake(id) { 
    if(confirm('確定要刪除嗎？')) { 
        await fetch(`/api/cakes/${id}`, { method: 'DELETE' }); 
        location.reload(); 
    } 
}

// --- Modal 邏輯 ---
function openEditModal(id, name, price, stock, expireDate, image) {
    const modal = document.getElementById('editModal');
    const title = document.getElementById('editModalTitle');
    
    const idInput = document.getElementById('editId');
    const nameInput = document.getElementById('editName');
    const priceInput = document.getElementById('editPrice');
    const stockInput = document.getElementById('editStock');
    const expiryInput = document.getElementById('editExpiry');
    
    const preview = document.getElementById('imagePreview');
    const placeholder = document.getElementById('uploadPlaceholder');
    const fileInput = document.getElementById('uploadInput');

    // ★ 關鍵修正：強制移除日期輸入框的 min 限制，讓你能選今天以前的日期
    if (expiryInput) {
        expiryInput.removeAttribute('min');
    }

    if (!modal) return;
    if(fileInput) fileInput.value = "";

    if (id) {
        title.innerText = "修改商品資料";
        idInput.value = id;
        nameInput.value = name;
        priceInput.value = price;
        stockInput.value = stock || 0;
        expiryInput.value = expireDate || new Date().toISOString().split('T')[0];

        if (image && image !== 'null' && image !== 'undefined') {
            preview.src = `/images/${image}`;
            preview.onerror = function() {
                this.style.display = 'none';
                placeholder.style.display = 'block';
            };
            preview.style.display = 'block';
            placeholder.style.display = 'none';
        } else {
            preview.style.display = 'none';
            placeholder.style.display = 'block';
        }

    } else {
        title.innerText = "新增商品資料";
        idInput.value = '';
        nameInput.value = '';
        priceInput.value = '';
        stockInput.value = 0;
        expiryInput.value = new Date().toISOString().split('T')[0]; 

        preview.src = "";
        preview.style.display = 'none';
        placeholder.style.display = 'block';
    }
    modal.style.display = 'flex';
}

// ★★★ 修正後的 confirmProduct ★★★
async function confirmProduct(action) {
    const id = document.getElementById('editId').value;
    const name = document.getElementById('editName').value;
    const price = document.getElementById('editPrice').value;
    const stock = document.getElementById('editStock').value;
    const expireDate = document.getElementById('editExpiry').value;
    
    const fileInput = document.getElementById('uploadInput');
    
    // 修改點：預設為 null (不改圖片)
    let imageName = null; 

    // 如果使用者真的選了新檔案，使用新檔名
    if (fileInput && fileInput.files && fileInput.files[0]) {
        imageName = fileInput.files[0].name;
    } 
    // 如果是「新增模式 (沒有ID)」且沒選圖片，才給預設圖
    else if (!id) {
        imageName = "beecream.jpg"; 
    }

    const method = id ? 'PUT' : 'POST';
    const url = id ? `/api/cakes/${id}` : '/api/cakes'; 
    
    if(!name || !price) {
        alert("請至少輸入名稱與價格！");
        return;
    }

    try {
        const payload = {
            name: name,
            price: parseInt(price),
            stock: parseInt(stock) || 0,
            expireDate: expireDate,
            // image: imageName, // 不要在這裡直接放 image
            description: "使用者新增商品", 
            isAvailable: true               
        };

        // 只有當 imageName 有值的時候 (代表有選新圖，或是新增商品)，才傳給後端
        if (imageName) {
            payload.image = imageName;
        }

        console.log("正在送出資料:", payload); 
        const response = await fetch(url, { 
            method: method, 
            headers: {'Content-Type':'application/json'}, 
            body: JSON.stringify(payload) 
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(`後端回應錯誤: ${response.status} - ${errorText}`);
        }
        alert(`${action} 成功！`);
        closeModal();
        location.reload();
    } catch (e) {
        console.error("操作失敗:", e);
        alert(`操作失敗！原因：${e.message}`);
    }
}

function previewUploadImage(input) {
    const preview = document.getElementById('imagePreview');
    const placeholder = document.getElementById('uploadPlaceholder');
    if (input.files && input.files[0]) {
        const reader = new FileReader();
        reader.onload = function(e) {
            preview.src = e.target.result;
            preview.style.display = 'block';
            placeholder.style.display = 'none';
        }
        reader.readAsDataURL(input.files[0]);
    }
}

function updateStockStepper(change) {
    const input = document.getElementById('editStock');
    let val = parseInt(input.value) || 0;
    val += change;
    if (val < 0) val = 0;
    input.value = val;
}

function openDetailModal(name, price, image, id) {
    const modal = document.getElementById('commonModal');
    const title = document.getElementById('modalTitle');
    const content = document.getElementById('modalContent');
    const footer = document.querySelector('.modal-footer');

    if (!modal) return;
    title.innerText = `商品詳情：${name}`;
    content.innerHTML = `
        <div style="display: flex; flex-direction: column; align-items: center; gap: 15px;">
            <img src="/images/${image}" 
                 style="width: 200px; height: 200px; object-fit: cover; border-radius: 20px; box-shadow: 0 5px 15px rgba(255,182,193,0.5);"
                 onerror="this.onerror=null; this.src='/images/beecream.jpg';">
            <div style="text-align: left; font-size: 16px; color: #666; line-height: 1.8;">
                <p><strong>編號：</strong> M00${id}</p>
                <p><strong>名稱：</strong> ${name}</p>
                <p><strong>價格：</strong> <span style="color: #ff6b81; font-weight: bold; font-size: 20px;">$${price}</span></p>
            </div>
        </div>
    `;
    if(footer) {
        footer.innerHTML = `<button class="btn btn-new" onclick="closeModal()">關閉</button>`;
    }
    modal.style.display = 'flex';
}

// =========================================================
// 4. ★ Service B：庫存管理
// =========================================================
async function loadStockPage() {
    const resCakes = await fetch('/api/cakes');
    const cakes = await resCakes.json();
    const tbody = document.getElementById('stockListBody');
    if (!tbody) return;

    const stockPromises = cakes.map(cake => fetch(`/api/stocks/${cake.id}`).then(res => res.json()));
    const stocks = await Promise.all(stockPromises);

    tbody.innerHTML = cakes.map((cake, i) => `
        <tr>
            <td><input type="checkbox"></td>
            <td>
                <img src="/images/${cake.image}" class="cake-img" 
                     onerror="this.onerror=null; this.src='/images/beecream.jpg';"
                     onclick="zoomImage(this.src, '${cake.name}')">
            </td>
            <td>M00${cake.id}</td>
            <td>${cake.name}</td>
            <td><span style="font-weight:bold; color:#ff6b81;">${stocks[i].quantity}</span></td>
            
            <td><button class="btn btn-show" onclick="openStockDetailModal('${cake.name}', ${cake.id}, ${cake.price}, '${cake.image}')">詳情</button></td>
            
            <td><button class="btn btn-edit" onclick="openStockAdjustmentModal(${cake.id}, '${cake.name}', ${stocks[i].quantity})">盤點</button></td>
            <td>${cake.expireDate || '2026-01-01'}</td>
        </tr>
    `).join('');
}

async function confirmStockAction() {
    const productId = document.getElementById('stockCakeId').value;
    const type = document.getElementById('stockType').value;
    const amount = document.getElementById('stockAmount').value;
    const note = document.getElementById('stockNote') ? document.getElementById('stockNote').value : ''; 
    
    if(!productId || !amount) {
        alert("請輸入商品 ID 與數量");
        return;
    }
    const url = type === '入庫' ? '/api/stocks/inbound' : '/api/stocks/outbound'; 
    try {
        const payload = { 
            productId: productId, 
            amount: parseInt(amount), 
            note: note || `前端手動${type}`
        };
        const response = await fetch(url, { 
            method: 'POST', 
            headers: { 'Content-Type': 'application/json' }, 
            body: JSON.stringify(payload) 
        });
        if (!response.ok) {
            const errData = await response.json();
            throw new Error(errData.error || "後端操作失敗");
        }
        alert(`${type} 成功！`);
        const modal = document.getElementById('stockModal');
        if(modal) modal.style.display = 'none';
        location.reload();
    } catch (e) {
        console.error(e);
        alert(`操作失敗：${e.message}`);
    }
}

async function confirmAdjustment(productId) {
    const quantity = document.getElementById('adjAmount').value;
    const actualId = document.getElementById('adjId') ? document.getElementById('adjId').value : productId;
    try {
        await fetch(`/api/stocks/${actualId}`, { 
            method: 'PUT', 
            headers: { 'Content-Type': 'application/json' }, 
            body: JSON.stringify({ quantity: parseInt(quantity) }) 
        });
        alert("庫存盤點更新成功！");
        closeModal();
        loadStockPage();
    } catch (e) {
        alert("盤點失敗: " + e.message);
    }
}

function updateStockModalStepper(change) {
    const input = document.getElementById('stockAmount');
    if(input) {
        let val = parseInt(input.value) || 0;
        val += change;
        if (val < 1) val = 1; 
        input.value = val;
    }
}

function openStockAdjustmentModal(id, name, quantity) {
    const adjAmount = prompt(`請輸入 ${name} (目前: ${quantity}) 的正確盤點數量：`, quantity);
    if (adjAmount !== null) {
        fetch(`/api/stocks/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ quantity: parseInt(adjAmount) })
        }).then(() => {
            alert('盤點完成');
            loadStockPage();
        }).catch((e) => {
            alert('盤點失敗');
        });
    }
}

function openStockDetailModal(name, id, price, image) {
    openDetailModal(name, price, image, id);
}

// =========================================================
// 5. ★ Service 5: 匯率分頁邏輯
// =========================================================
async function loadRatePage() {
    const tbody = document.getElementById('rateListBody');
    const select = document.getElementById('currencySelect');
    
    try {
        console.log("開始載入匯率頁面資料...");
        
        const resRates = await fetch('http://localhost:8080/api/stocks/exchange-rates')
        const rates = await resRates.json();
        
        console.log(rates);
        if (select) {
            let rateArray = Array.isArray(rates) ? rates : [];
            if (!Array.isArray(rates) && rates.rates) {
                rateArray = Object.keys(rates.rates).map(key => ({
                    currency: key.toUpperCase(),
                    rate: rates.rates[key],
                    description: key.toUpperCase()
                }));
            }

            if (rateArray.length > 0) {
                select.innerHTML = rateArray.map(r => 
                    `<option value="${r.rate}">${r.description || r.currency} (${r.currency})</option>`
                ).join('');
                console.log("匯率選單載入完成");
            } else {
                select.innerHTML = `<option value="1">台幣 (TWD)</option>`;
                console.warn("未獲取到有效匯率數組");
            }
        }       

        const resVal = await fetch('http://localhost:8080/api/stocks/valuation');
        const data = await resVal.json(); 
        console.log(data);
        if (!tbody) return;

        if (!data || data.length === 0 || data.error) {
            tbody.innerHTML = `<tr><td colspan="6" style="padding:20px;">${data.error || "目前無庫存資料"}</td></tr>`;
            return;
        }

        const productImages = await Promise.all(
            data.products.map(async (item) => {
                try {
                    const res = await fetch(`http://localhost:8080/api/cakes/${item.productId}`);
                    if (!res.ok) throw new Error("無法取得圖片");
                    const cakeData = await res.json();
                    return cakeData.image || "beecream.jpg";
                } catch (e) {
                    console.warn(`取得 ProductID ${item.productId} 圖片失敗:`, e.message);
                    return "beecream.jpg";
                }
            })
        );

        tbody.innerHTML = data.products.map((item, i) => `
            <tr>
                <td>
                    <img src="/images/${productImages[i]}" class="cake-img"
                        onerror="this.onerror=null; this.src='/images/beecream.jpg';"
                        onclick="zoomImage(this.src, '${item.name}')">
                </td>
                
                <td>M00${item.productId}</td>
                <td>${item.name}</td>
                <td style="font-weight: bold;">${item.stock}</td>
                <td class="twd-price" data-twd="${item.totalValue}">$${item.totalValue.toLocaleString()}</td>
                <td class="converted-price" style="color:#ff6b81; font-weight:bold;">計算中...</td>
            </tr>
        `).join('');
        
        setTimeout(calculateRate, 300);

    } catch(e) { 
        console.error("估值載入失敗:", e); 
        if(tbody) {
            tbody.innerHTML = `<tr><td colspan="6" style="color:red; padding:20px;">連線失敗: ${e.message}</td></tr>`;
        }
    }
}

function calculateRate() {
    const select = document.getElementById('currencySelect');
    if (!select) return;
    
    const rate = parseFloat(select.value);
    const twdElements = document.querySelectorAll('.twd-price');
    const targetElements = document.querySelectorAll('.converted-price');

    twdElements.forEach((el, i) => {
        const twdValue = parseFloat(el.getAttribute('data-twd'));
        if (!isNaN(twdValue) && targetElements[i]) {
            const converted = (twdValue * rate).toFixed(2);
            targetElements[i].innerText = converted;
        }
    });
    
    createBurst(window.innerWidth / 2, window.innerHeight / 2);
}


// =========================================
// 6. ★ Service C：警示系統 
// =========================================
async function loadWarningPage(tabId) {
    if (!tabId) tabId = 'low';

    if (tabId === 'low') {
        const resLow = await fetch('http://localhost:8080/api/warnings/low-stock');
        const lowStocks = await resLow.json();

        const lowCount = document.getElementById('count-low');
        if (lowCount) lowCount.textContent = lowStocks.length;

        const lowBody = document.getElementById('list-low');
        if (!lowBody) return;

        if (!Array.isArray(lowStocks) || lowStocks.length === 0) {
            lowBody.innerHTML = `<tr><td colspan="7" style="padding:20px; text-align:center;">目前沒有低庫存資料</td></tr>`;
            return;
        }

        const productImages = await Promise.all(
            lowStocks.map(async item => {
                try {
                    const res = await fetch(`http://localhost:8080/api/cakes/${item.productId}`);
                    const cake = await res.json();
                    return cake.image || 'beecream.jpg';
                } catch {
                    return 'beecream.jpg';
                }
            })
        );

        const productRows = lowStocks.map((item, i) => `
            <tr>
                <td>${i + 1}</td>
                <td><img src="/images/${productImages[i]}" class="cake-img"
                         onerror="this.onerror=null; this.src='/images/beecream.jpg';"></td>
                <td>M00${item.productId}</td>
                <td>${item.name}</td>
                <td style="color:#ff6b81; font-weight:bold;">${item.stock}</td>
            </tr>
        `).join('');

        const notifyButtonRow = `
        <tr>
            <td colspan="7" style="text-align:center; padding:10px;">
                <button class="btn btn-show" onclick="triggerNotifyall()">發送所有通知</button>
            </td>
        </tr>
        `;

        lowBody.innerHTML = notifyButtonRow + productRows;
    }

    if (tabId === 'soon') {
        const resSoon = await fetch('http://localhost:8080/api/warnings/expiry');
        const soonItems = await resSoon.json();

        const soonCount = document.getElementById('count-soon');
        if (soonCount) soonCount.textContent = soonItems.length;

        const soonBody = document.getElementById('list-soon');
        if (!soonBody) return;

        if (!Array.isArray(soonItems) || soonItems.length === 0) {
            soonBody.innerHTML = `<tr><td colspan="9" style="padding:20px; text-align:center;">目前沒有即期商品</td></tr>`;
            return;
        }

        const productImages = await Promise.all(
            soonItems.map(async item => {
                try {
                    const res = await fetch(`http://localhost:8080/api/cakes/${item.productId}`);
                    const cake = await res.json();
                    return cake.image || 'beecream.jpg';
                } catch {
                    return 'beecream.jpg';
                }
            })
        );

        const productRows = soonItems.map((item, i) => {
            const today = new Date();
            const expireDate = new Date(item.expireDate);
            const remainingDays = Math.max(Math.ceil((expireDate - today) / (1000*60*60*24)), 0);
            return `
            <tr>
                <td>${i + 1}</td>
                <td><img src="/images/${productImages[i]}" class="cake-img"
                         onerror="this.onerror=null; this.src='/images/beecream.jpg';"></td>
                <td>M00${item.productId}</td>
                <td>${item.name}</td>
                <td style="color:#ff6b81; font-weight:bold;">${item.stock}</td>
                <td>${item.expireDate}</td>
                <td>${remainingDays}</td>
            </tr>
            `;
        }).join('');

        const notifyButtonRow = `
        <tr>
            <td colspan="9" style="text-align:center; padding:10px;">
                <button class="btn btn-show" onclick="triggerNotifyall()">發送所有通知</button>
            </td>
        </tr>
        `;

        soonBody.innerHTML = notifyButtonRow + productRows;
    }

    if (tabId === 'expired') {
        const resExpired = await fetch('http://localhost:8080/api/warnings/deadline');
        const expiredItems = await resExpired.json();

        const expiredCount = document.getElementById('count-expired');
        if (expiredCount) expiredCount.textContent = expiredItems.length;

        const expiredBody = document.getElementById('list-expired');
        if (!expiredBody) return;

        if (!Array.isArray(expiredItems) || expiredItems.length === 0) {
            expiredBody.innerHTML = `<tr><td colspan="9" style="padding:20px; text-align:center;">目前沒有過期商品</td></tr>`;
            return;
        }

        const productImages = await Promise.all(
            expiredItems.map(async item => {
                try {
                    const res = await fetch(`http://localhost:8080/api/cakes/${item.productId}`);
                    const cake = await res.json();
                    return cake.image || 'beecream.jpg';
                } catch {
                    return 'beecream.jpg';
                }
            })
        );

        const productRows = expiredItems.map((item, i) => {
            const today = new Date();
            const expireDate = new Date(item.expireDate);
            const remainingDays = Math.max(Math.ceil((expireDate - today) / (1000*60*60*24)), 0);
            return `
            <tr>
                <td>${i + 1}</td>
                <td><img src="/images/${productImages[i]}" class="cake-img"
                         onerror="this.onerror=null; this.src='/images/beecream.jpg';"></td>
                <td>M00${item.productId}</td>
                <td>${item.name}</td>
                <td style="color:#ff6b81; font-weight:bold;">${item.stock}</td>
                <td>${item.expireDate}</td>
                <td>${remainingDays}</td>
                <td>${item.notifyTime || ''}</td>
                <td></td>
            </tr>
            `;
        }).join('');

        const notifyButtonRow = `
        <tr>
            <td colspan="9" style="text-align:center; padding:10px;">
                <button class="btn btn-show" onclick="triggerNotifyall()">發送所有通知</button>
            </td>
        </tr>
        `;

        expiredBody.innerHTML = notifyButtonRow + productRows;
    }
}


function openThresholdModal(id, name) {
    const newThreshold = prompt(`請設定 ${name} 的低庫存警示門檻：`, 5);
    if (newThreshold) {
        confirmThreshold(id, newThreshold);
    }
}

async function triggerNotifyall() {
    try {
        const targetEmail = encodeURIComponent('peggy331441@gmail.com');
        const res = await fetch(`http://localhost:8080/api/warnings/notify?targetEmail=${targetEmail}`, { 
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
        });

        if (!res.ok) {
            throw new Error(`HTTP error! status: ${res.status}`);
        }
        console.log('通知成功');
    } catch (e) {
        console.error('通知失敗:', e);
    }
}

async function triggerNotify(type, cakeName) {
    await fetch('http://localhost:8080/api/warnings/notify', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ message: `【系統通知】${cakeName} 為 ${type}` })
    });
}

// =========================================
// 7. 工具函數：燈箱與縮放 
// =========================================
function zoomImage(src, name) {
    const modal = document.getElementById('commonModal');
    const content = document.getElementById('modalContent');
    document.getElementById('modalTitle').innerText = `預覽：${name}`;
    content.innerHTML = `<div style="text-align:center;"><img src="${src}" style="max-width:100%; border-radius:20px;" onerror="this.onerror=null; this.src='/images/beecream.jpg';"></div>`;
    
    const footer = modal.querySelector('.modal-footer');
    if(footer) {
        footer.innerHTML = `<button class="btn btn-new" onclick="closeModal()">關閉</button>`;
    }
    
    modal.style.display = 'flex';
}

function closeModal() { 
    const modal = document.getElementById('commonModal');
    if(modal) modal.style.display = 'none'; 
    const editModal = document.getElementById('editModal');
    if(editModal) editModal.style.display = 'none';
    const stockModal = document.getElementById('stockModal');
    if(stockModal) stockModal.style.display = 'none';
}