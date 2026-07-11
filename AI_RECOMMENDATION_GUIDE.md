# 🤖 Hướng dẫn sử dụng tính năng AI Gợi ý Chi phí

## Giới thiệu

Tính năng **AI Gợi ý Chi phí** giúp khách hàng:

- Nhập ngân sách muốn dùng
- Nhận 4 chiến lược chọn món khác nhau từ AI
- Chọn chiến lược phù hợp nhất
- Tự động thêm các món vào giỏ hàng

## Cách sử dụng

### 1. Truy cập gợi ý AI

Trên màn hình menu, nhấn nút **🤖 Gợi ý theo ngân sách** ở góc phải

![Alt text](../../docs/ai-button.png)

### 2. Nhập thông tin

**Modal gợi ý sẽ hiển thị:**

- **Ngân sách (VNĐ)**: Nhập số tiền bạn muốn dùng (vd: 100000)
- **Số người**: Nhập số người ăn (mặc định là 1)
- Nhấn **Lấy gợi ý AI**

### 3. Xem 4 chiến lược gợi ý

AI sẽ đưa ra 4 cách chọn:

#### 🔥 Chiến lược 1: Tối đa hóa số lượng

- Chọn những món **rẻ nhất**
- Mua **nhiều nhất** có thể
- Phù hợp: _Ai đó đói lắm, muốn ăn no_

#### ⭐ Chiến lược 2: Các món phổ biến

- Chọn những món **bán chạy nhất**
- **Được yêu thích** của khách hàng
- Phù hợp: _Muốn ăn những món ngon tiêu chuẩn_

#### 🎯 Chiến lược 3: Cân bằng đa dạng

- Mix **nhiều loại** (khai vị, chính, tráng miệng)
- **Trị giá phù hợp** với ngân sách
- Phù hợp: _Muốn ăn đủ các thể loại_

#### 💡 Chiến lược 4: Combo thông minh

- Chọn **combo** hoặc bộ có sẵn
- **Giá/chất lượng tốt nhất**
- Phù hợp: _Muốn tiết kiệm + ăn ngon_

### 4. Thêm vào giỏ

Nhấn **Thêm vào giỏ** trên chiến lược bạn chọn

✅ Các món sẽ **tự động được thêm** vào giỏ hàng
✅ Modal sẽ **tự động đóng**
✅ Bạn sẽ được **dẫn đến giỏ hàng**

## Ví dụ thực tế

**Bạn có ngân sách 250.000 đ cho 2 người**

```
📋 Gợi ý 1: Tối đa hóa số lượng
   - Cơm chiên (25k) x 1
   - Canh chua (20k) x 1
   - Rau muống xào (15k) x 2
   - Nước mía (15k) x 2
   → Tổng: 245.000 đ (6 phần)

📋 Gợi ý 2: Các món phổ biến
   - Phở bò (50k) x 2
   - Nem rán (40k) x 1
   - Gà nướng (80k) x 1
   - Trà chanh (20k) x 1
   → Tổng: 240.000 đ

📋 Gợi ý 3: Cân bằng đa dạng
   - Mì Ý (60k)
   - Cơm tấm (45k)
   - Tôm cuốn (50k)
   - Bánh flan (30k)
   → Tổng: 185.000 đ

📋 Gợi ý 4: Combo thông minh
   - Combo gà rán + cơm + nước (120k)
   - Canh chua + rau muống (35k)
   - Kem tráng miệng (50k)
   → Tổng: 205.000 đ
```

## Công nghệ sử dụng

- **OpenAI GPT-3.5-turbo** API
- **Thông minh**: Gợi ý dựa trên **thực tế từ AI**
- **Nhanh**: Phản hồi trong **vài giây**
- **Linh hoạt**: Hỗ trợ **mọi ngân sách**

## Xử lý lỗi

### ⚠️ Lỗi: "Vui lòng nhập ngân sách hợp lệ"

→ Kiểm tra ngân sách > 0

### ⚠️ Lỗi: "Không tìm thấy gợi ý nào"

→ Ngân sách quá thấp hoặc không có món ăn nào
→ Thử tăng ngân sách

### ⚠️ Lỗi: "Lỗi khi lấy gợi ý"

→ Kiểm tra kết nối internet
→ Kiểm tra API key OpenAI trong `application.properties`
→ Restart ứng dụng

## Cấu hình

File: `src/main/resources/application.properties`

```properties
# OpenAI configuration
openai.api-key=sk-proj-YOUR_API_KEY_HERE
openai.model=gpt-3.5-turbo
```

## API Endpoints

### Lấy gợi ý chi phí

**POST** `/api/foods/recommend/budget`

**Request:**

```json
{
  "budget": 250000,
  "numberOfPeople": 2,
  "preferences": "balance"
}
```

**Response:**

```json
{
  "budget": 250000,
  "options": [
    {
      "strategyName": "Tối đa hóa số lượng",
      "description": "Chọn những món rẻ nhất để mua nhiều nhất",
      "foods": [
        {
          "foodId": 1,
          "foodName": "Cơm chiên",
          "price": 25000,
          "category": "Món chính",
          "quantity": 1
        }
      ],
      "totalPrice": 245000
    }
  ],
  "explanation": "Đã tạo 4 chiến lược gợi ý dựa trên AI"
}
```

## 💡 Mẹo hay

1. **Nhập ngân sách hơi cao hơn**: AI sẽ có thêm lựa chọn
2. **Thay đổi số người**: Gợi ý sẽ khác nhau
3. **Kết hợp gợi ý**: Chọn mon từ 2 chiến lược khác nhau

## 📞 Hỗ trợ

Nếu có vấn đề:

1. Kiểm tra `application.properties` có API key không
2. Test API bằng Postman hoặc curl
3. Xem logs trong console khi chạy ứng dụng

---

**Phiên bản**: 1.0  
**Cập nhật**: 23/06/2026
