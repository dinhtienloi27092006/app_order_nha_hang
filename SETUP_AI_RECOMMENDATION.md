## 🔧 Setup AI Recommendation Feature

### 1. OpenAI API Key

Bạn cần có **OpenAI API key** để sử dụng tính năng này.

**Cách lấy:**

1. Truy cập: https://platform.openai.com/account/api-keys
2. Đăng nhập bằng account OpenAI (hoặc tạo tài khoản mới)
3. Nhấn "Create new secret key"
4. Copy key vừa tạo

### 2. Cấu hình ứng dụng

**File:** `src/main/resources/application.properties`

```properties
# OpenAI configuration
openai.api-key=sk-proj-YOUR_KEY_HERE
openai.model=gpt-3.5-turbo
```

⚠️ **Cảnh báo**:

- Không commit `application.properties` nếu có thật API key
- Dùng environment variables thay vào trong production

### 3. Environment Variables (Recommended cho Production)

**Windows:**

```cmd
setx OPENAI_API_KEY "sk-proj-YOUR_KEY_HERE"
```

**Linux/Mac:**

```bash
export OPENAI_API_KEY="sk-proj-YOUR_KEY_HERE"
```

**Cập nhật application.properties:**

```properties
openai.api-key=${OPENAI_API_KEY}
```

### 4. Docker (nếu dùng)

**Dockerfile:**

```dockerfile
FROM openjdk:17
ARG OPENAI_API_KEY
ENV OPENAI_API_KEY=${OPENAI_API_KEY}
COPY target/restaurant-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Build:**

```bash
docker build --build-arg OPENAI_API_KEY=sk-proj-YOUR_KEY_HERE -t restaurant:latest .
```

### 5. Chi phí & Giới hạn

**OpenAI Pricing (GPT-3.5-turbo):**

- ~$0.001 - 0.002 per request (rất rẻ)
- 1 request = 1 lần gợi ý

**Free Credits:**

- Tài khoản mới: $5-18 free credits trong 3 tháng
- Đủ cho hàng trăm requests

### 6. Troubleshooting

#### API Key không hợp lệ

```
Error: OpenAI API returned status code: 401
```

→ Kiểm tra lại API key có đúng không

#### Ngân sách hết

```
Error: You exceeded your current quota
```

→ Thêm phương thức thanh toán trên OpenAI dashboard

#### Network timeout

```
Error: Connection timeout
```

→ Kiểm tra kết nối internet

### 7. Test API

**Dùng curl:**

```bash
curl -X POST http://localhost:8080/api/foods/recommend/budget \
  -H "Content-Type: application/json" \
  -d '{
    "budget": 100000,
    "numberOfPeople": 1,
    "preferences": "balance"
  }'
```

**Dùng Postman:**

1. New → Request
2. Method: POST
3. URL: `http://localhost:8080/api/foods/recommend/budget`
4. Headers: `Content-Type: application/json`
5. Body (raw JSON):

```json
{
  "budget": 100000,
  "numberOfPeople": 1,
  "preferences": "balance"
}
```

### 8. Performance Optimization

**Nếu chậm, hãy:**

1. **Dùng model nhanh hơn:**

```properties
openai.model=gpt-3.5-turbo  # Nhanh & rẻ
# Hoặc
openai.model=gpt-4           # Chính xác hơn nhưng chậm & đắt
```

2. **Cache results** (lần sau ko cần gọi AI):

```java
// Sẽ implement sau
private Map<String, BudgetRecommendationResponse> cache = new HashMap<>();
```

3. **Giới hạn tần suất gọi API**:

```java
@RateLimiter(permits = 10, duration = "1m")  // Max 10 calls/min
public BudgetRecommendationResponse getRecommendations(...) { ... }
```

### 9. Security Best Practices

- ✅ Dùng environment variables, không hardcode key
- ✅ Set API key restrictions trên OpenAI dashboard
- ✅ Monitor API usage để phát hiện abuse
- ✅ Implement rate limiting để chống DDoS
- ✅ Log requests cho audit trail

### 10. Features có thể thêm sau

- [ ] Caching responses
- [ ] Rate limiting
- [ ] Custom recommendation prompts
- [ ] Support cho multiple AI providers (Claude, Gemini, etc)
- [ ] Machine learning model training từ user choices
- [ ] Analytics: món nào được gợi ý nhiều nhất
- [ ] A/B testing: so sánh 2 strategies

---

**Phiên bản:** 1.0  
**Cập nhật:** 23/06/2026
