# 🚀 Quick Start - AI Recommendation Feature

## ⚡ 3 bước để chạy

### 1️⃣ Cấu hình API Key (1 phút)

**Windows Command Prompt:**

```cmd
setx OPENAI_API_KEY "sk-proj-YOUR_API_KEY_HERE"
```

Hoặc sửa trực tiếp file `src/main/resources/application.properties`:

```properties
openai.api-key=sk-proj-YOUR_API_KEY_HERE
openai.model=gpt-3.5-turbo
```

### 2️⃣ Build dự án (1 phút)

```bash
cd d:\Project_PTPMUD
mvn clean package -DskipTests
```

✅ Build SUCCESS nếu không có lỗi

### 3️⃣ Chạy ứng dụng (30 giây)

```bash
mvn spring-boot:run
```

Hoặc:

```bash
java -jar target/restaurant-0.0.1-SNAPSHOT.jar
```

✅ Truy cập: http://localhost:8080

---

## 💡 Test tính năng (1 phút)

1. Mở trang http://localhost:8080
2. Nhấn nút 🤖 **Gợi ý theo ngân sách**
3. Nhập:
   - Ngân sách: **100000**
   - Số người: **1**
4. Nhấn **Lấy gợi ý AI** ⏳ (chờ 2-5 giây)
5. Chọn một chiến lược & nhấn **Thêm vào giỏ** ✨

---

## 📱 Giao diện

### Nút gợi ý

```
┌─────────────────────────────────────────┐
│ 🤖 Gợi ý theo ngân sách                  │
└─────────────────────────────────────────┘
  ↓ Nhấn nút này
```

### Modal gợi ý

```
┌─────────────────────────────────────────┐
│ 🤖 Gợi ý món ăn theo ngân sách        ✕ │
├─────────────────────────────────────────┤
│ Ngân sách (VNĐ):                        │
│ [_______________]                       │
│                                         │
│ Số người:                               │
│ [_______]                               │
│                                         │
│ [ Lấy gợi ý AI ]                        │
├─────────────────────────────────────────┤
│                                         │
│ 📋 Tối đa hóa số lượng                  │
│ Tổng: 245.000 đ                        │
│ Chọn những món rẻ nhất để mua...       │
│ • Cơm chiên 25k                         │
│ • Canh chua 20k                         │
│ [ Thêm vào giỏ ]                        │
│                                         │
│ 📋 Các món phổ biến                     │
│ ...                                     │
│                                         │
│ 📋 Cân bằng đa dạng                     │
│ ...                                     │
│                                         │
│ 📋 Combo thông minh                     │
│ ...                                     │
│                                         │
└─────────────────────────────────────────┘
```

---

## 🔧 Troubleshooting nhanh

| Vấn đề                           | Giải pháp                                       |
| -------------------------------- | ----------------------------------------------- |
| "Vui lòng nhập ngân sách hợp lệ" | Nhập số > 0                                     |
| "Lỗi khi lấy gợi ý"              | Kiểm tra API key trong `application.properties` |
| "Timeout"                        | Chờ thêm 10 giây hoặc restart ứng dụng          |
| "Không có gợi ý nào"             | Tăng ngân sách hoặc thêm món vào DB             |
| "Button không có tác dụng"       | Reload trang (F5)                               |

---

## 🎯 Các ví dụ

### Ví dụ 1: Ngân sách 50k, 1 người

```
✅ Gợi ý 1: Tối đa hóa số lượng
   - Canh chua 15k
   - Rau muống 15k
   - Nước mía 15k
   Tổng: 45.000đ (3 món)

✅ Gợi ý 2: Các món phổ biến
   - Phở bò 40k
   - Trà chanh 10k
   Tổng: 50.000đ

✅ Gợi ý 3: Cân bằng đa dạng
   - Mì Ý 35k
   - Trà nóng 15k
   Tổng: 50.000đ

✅ Gợi ý 4: Combo thông minh
   - Combo thịt nướng 50k
   Tổng: 50.000đ
```

### Ví dụ 2: Ngân sách 200k, 2 người

```
✅ Gợi ý 1: Tối đa hóa số lượng (9 món)
   Total: 195.000đ

✅ Gợi ý 2: Các món phổ biến (5 món)
   Total: 185.000đ

✅ Gợi ý 3: Cân bằng đa dạng (6 món, mix thể loại)
   Total: 195.000đ

✅ Gợi ý 4: Combo thông minh (3 combos)
   Total: 190.000đ
```

---

## 📊 Performance

| Metric         | Giá trị    |
| -------------- | ---------- |
| Response time  | 2-5 giây   |
| First load     | < 1 giây   |
| Modal display  | Instant    |
| Add to cart    | < 100ms    |
| Monthly cost   | $3-10      |
| Requests/month | ~1000-3000 |

---

## ✅ Checklist trước khi deploy

- [ ] API key được cấu hình
- [ ] Build thành công
- [ ] Ứng dụng chạy không lỗi
- [ ] Test tính năng gợi ý
- [ ] Kiểm tra giỏ hàng cập nhật đúng
- [ ] Test trên mobile
- [ ] Kiểm tra error handling

---

## 🎓 Tiếp theo?

1. **Đọc hướng dẫn đầy đủ:** [AI_RECOMMENDATION_GUIDE.md](AI_RECOMMENDATION_GUIDE.md)
2. **Setup chi tiết:** [SETUP_AI_RECOMMENDATION.md](SETUP_AI_RECOMMENDATION.md)
3. **Thông tin kỹ thuật:** [INTEGRATION_SUMMARY.md](INTEGRATION_SUMMARY.md)
4. **Danh sách thay đổi:** [CHANGELOG.md](CHANGELOG.md)

---

## 🆘 Cần giúp?

1. **Logs**: Mở console khi chạy ứng dụng để xem chi tiết
2. **Test API**: Dùng `test_api.sh` hoặc Postman
3. **Docs**: Xem các file markdown trong project root
4. **Issues**: Kiểm tra mục "Troubleshooting nhanh" ở trên

---

**⏱️ Thời gian setup: ~5 phút**  
**✅ Sẵn sàng sử dụng!**
