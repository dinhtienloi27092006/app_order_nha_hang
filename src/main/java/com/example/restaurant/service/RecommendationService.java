package com.example.restaurant.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.restaurant.dto.BudgetRecommendationRequest;
import com.example.restaurant.dto.BudgetRecommendationResponse;
import com.example.restaurant.dto.RecommendationOption;
import com.example.restaurant.dto.RecommendationOption.FoodRecommendation;
import com.example.restaurant.entity.Food;
import com.example.restaurant.repository.FoodRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class RecommendationService {
    
    private final FoodRepository foodRepository;
    
    @Value("${openai.api-key}")
    private String openaiApiKey;
    
    @Value("${openai.model:gpt-3.5-turbo}")
    private String model;

    public BudgetRecommendationResponse getRecommendations(BudgetRecommendationRequest request) {
        try {
            List<Food> allFoods = foodRepository.findAll();
            
            if (allFoods.isEmpty()) {
                throw new IllegalArgumentException("Không có món ăn nào trong hệ thống");
            }
            
            // Gọi OpenAI API để lấy 4 chiến lược gợi ý
            String aiResponse = callOpenAIForRecommendations(request, allFoods);
            
            // Parse response từ OpenAI
            List<RecommendationOption> options = parseAIResponse(aiResponse, request, allFoods);
            
            return new BudgetRecommendationResponse(
                request.getBudget(),
                options,
                "Đã tạo 4 chiến lược gợi ý dựa trên AI"
            );
        } catch (Exception e) {
            log.error("Lỗi khi gợi ý đồ ăn", e);
            throw new RuntimeException("Lỗi gợi ý: " + e.getMessage());
        }
    }

    private String callOpenAIForRecommendations(BudgetRecommendationRequest request, List<Food> foods) {
        try {
            // Định dạng giá tiền chính xác theo VNĐ
            String foodList = foods.stream()
                .map(f -> f.getName() + " (" + (int) f.getPrice() + " VNĐ, " + (f.getCategory() != null ? f.getCategory() : "Món ăn") + ")")
                .collect(Collectors.joining(", "));
            
            String prompt = String.format(
                "Khách hàng có ngân sách %s VNĐ và muốn đặt món ăn cho %s người. " +
                "Danh sách các món ăn có trong thực đơn của nhà hàng: %s\n\n" +
                "Hãy đưa ra đúng 4 phương án chọn món khác nhau phù hợp với ngân sách này để khách hàng lựa chọn, tất cả đều tuân theo tiêu chí **Cân bằng đa dạng** (kết hợp hài hòa món chính, món nem kèm và đồ uống giải khát):\n" +
                "1. Phương án cân bằng 1\n" +
                "2. Phương án cân bằng 2\n" +
                "3. Phương án cân bằng 3\n" +
                "4. Phương án cân bằng 4\n\n" +
                "Yêu cầu định dạng kết quả trả về chỉ bao gồm chuỗi JSON duy nhất có cấu trúc sau:\n" +
                "{\n" +
                "  \"strategies\": [\n" +
                "    {\n" +
                "      \"name\": \"Tên phương án (ví dụ: Phương án cân bằng 1)\",\n" +
                "      \"description\": \"Mô tả chi tiết phương án\",\n" +
                "      \"recommended_foods\": [\n" +
                "        {\n" +
                "          \"name\": \"Tên món ăn (phải khớp chính xác với tên trong danh sách thực đơn ở trên)\",\n" +
                "          \"quantity\": số lượng phần ăn mong muốn (kiểu số nguyên)\n" +
                "        }\n" +
                "      ],\n" +
                "      \"reason\": \"Lý do chọn lựa các món này\"\n" +
                "    }\n" +
                "  ]\n" +
                "}\n\n" +
                "CHÚ Ý: Chỉ trả về chuỗi JSON thô, không bọc trong markdown (```json), không chứa bất kỳ văn bản giải thích nào khác ngoài JSON.",
                (int) request.getBudget(),
                request.getNumberOfPeople() != null ? request.getNumberOfPeople() : 1,
                foodList
            );
            
            // Tạo request cho OpenAI
            String jsonRequest = createOpenAIRequest(prompt);
            
            // Call OpenAI API
            String response = callOpenAI(jsonRequest);
            
            return extractContentFromResponse(response);
        } catch (Exception e) {
            log.error("Lỗi gọi OpenAI API", e);
            return generateFallbackResponse(request);
        }
    }
    
    private String createOpenAIRequest(String prompt) {
        return String.format(
            "{\"model\": \"%s\", \"messages\": [{\"role\": \"user\", \"content\": \"%s\"}], \"temperature\": 0.7}",
            model,
            escapeJson(prompt)
        );
    }
    
    private String escapeJson(String str) {
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
    
    private String callOpenAI(String jsonRequest) throws Exception {
        java.net.URL url = new java.net.URL("https://api.openai.com/v1/chat/completions");
        java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
        
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + openaiApiKey);
        conn.setConnectTimeout(10000); // 10 seconds timeout
        conn.setReadTimeout(15000);    // 15 seconds read timeout
        conn.setDoOutput(true);
        
        try (var os = conn.getOutputStream()) {
            byte[] input = jsonRequest.getBytes("utf-8");
            os.write(input, 0, input.length);
        }
        
        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            throw new Exception("OpenAI API returned status code: " + responseCode);
        }
        
        StringBuilder response = new StringBuilder();
        try (var br = new java.io.BufferedReader(
                 new java.io.InputStreamReader(conn.getInputStream(), "utf-8"))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }
        
        return response.toString();
    }
    
    private String extractContentFromResponse(String apiResponse) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(apiResponse);
            String content = root.path("choices").path(0).path("message").path("content").asText();
            
            // Xử lý loại bỏ bọc markdown ```json ... ``` nếu AI trả về
            if (content.contains("```json")) {
                content = content.substring(content.indexOf("```json") + 7);
                if (content.contains("```")) {
                    content = content.substring(0, content.lastIndexOf("```"));
                }
            } else if (content.contains("```")) {
                content = content.substring(content.indexOf("```") + 3);
                if (content.contains("```")) {
                    content = content.substring(0, content.lastIndexOf("```"));
                }
            }
            return content.trim();
        } catch (Exception e) {
            log.error("Lỗi parse response từ OpenAI", e);
            return generateFallbackResponse(new BudgetRecommendationRequest());
        }
    }
    
    private List<RecommendationOption> parseAIResponse(String jsonResponse, 
            BudgetRecommendationRequest request, List<Food> allFoods) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(jsonResponse);
            
            List<RecommendationOption> options = new ArrayList<>();
            JsonNode strategies = root.path("strategies");
            
            if (strategies.isMissingNode() || !strategies.isArray()) {
                strategies = root.get("strategies");
                if (strategies == null || !strategies.isArray()) {
                    return generateFallbackOptions(request, allFoods);
                }
            }
            
            for (JsonNode strategy : strategies) {
                RecommendationOption option = new RecommendationOption();
                option.setStrategyName(strategy.path("name").asText("Chiến lược gợi ý"));
                option.setDescription(strategy.path("description").asText(""));
                
                List<FoodRecommendation> foods = new ArrayList<>();
                JsonNode recommendedFoods = strategy.path("recommended_foods");
                double totalPrice = 0;
                
                if (recommendedFoods.isArray()) {
                    for (JsonNode foodNode : recommendedFoods) {
                        String name = "";
                        int quantity = 1;
                        
                        if (foodNode.isObject()) {
                            name = foodNode.path("name").asText("");
                            quantity = foodNode.path("quantity").asInt(1);
                        } else if (foodNode.isTextual()) {
                            name = foodNode.asText("");
                        }
                        
                        if (name.isEmpty()) continue;
                        
                        Food food = findFoodByName(name, allFoods);
                        
                        if (food != null) {
                            final int foodId = food.getId();
                            FoodRecommendation existing = foods.stream()
                                .filter(f -> f.getFoodId().equals(foodId))
                                .findFirst()
                                .orElse(null);
                            
                            if (existing != null) {
                                existing.setQuantity(existing.getQuantity() + quantity);
                            } else {
                                FoodRecommendation rec = new FoodRecommendation(
                                    food.getId(),
                                    food.getName(),
                                    food.getPrice(),
                                    food.getCategory(),
                                    quantity
                                );
                                foods.add(rec);
                            }
                            totalPrice += food.getPrice() * quantity;
                        }
                    }
                }
                
                option.setFoods(foods);
                option.setTotalPrice(totalPrice);
                options.add(option);
            }
            
            return options;
        } catch (Exception e) {
            log.error("Lỗi parse JSON từ OpenAI: " + jsonResponse, e);
            return generateFallbackOptions(request, allFoods);
        }
    }
    
    private Food findFoodByName(String name, List<Food> allFoods) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        String cleanName = name.trim().toLowerCase();
        
        // 1. Khớp chính xác (không phân biệt hoa thường)
        Food match = allFoods.stream()
            .filter(f -> f.getName().trim().equalsIgnoreCase(cleanName))
            .findFirst()
            .orElse(null);
        if (match != null) return match;
        
        // 2. Khớp theo contains (tên trong DB chứa tên AI gợi ý hoặc ngược lại)
        match = allFoods.stream()
            .filter(f -> f.getName().toLowerCase().contains(cleanName) || cleanName.contains(f.getName().toLowerCase()))
            .findFirst()
            .orElse(null);
        if (match != null) return match;
        
        return null;
    }
    
    private List<RecommendationOption> generateFallbackOptions(BudgetRecommendationRequest request, 
            List<Food> allFoods) {
        List<RecommendationOption> options = new ArrayList<>();
        double budget = request.getBudget();
        int people = request.getNumberOfPeople() != null ? request.getNumberOfPeople() : 1;
        
        List<Food> mains = allFoods.stream()
            .filter(f -> f.getName().contains("Bún") || f.getName().toLowerCase().contains("chả") || (f.getCategory() != null && f.getCategory().toLowerCase().contains("chính")))
            .collect(Collectors.toList());
        List<Food> sides = allFoods.stream()
            .filter(f -> f.getName().contains("Nem") || f.getName().contains("Bánh") || (f.getCategory() != null && f.getCategory().toLowerCase().contains("thêm")))
            .collect(Collectors.toList());
        List<Food> drinks = allFoods.stream()
            .filter(f -> f.getName().contains("Trà") || f.getName().contains("Nước") || f.getName().contains("Bia") || f.getName().contains("Pepsi") || (f.getCategory() != null && f.getCategory().toLowerCase().contains("uống")))
            .collect(Collectors.toList());

        if (mains.isEmpty()) mains = allFoods;
        if (sides.isEmpty()) sides = allFoods;
        if (drinks.isEmpty()) drinks = allFoods;

        // Generate 4 Balanced Options
        for (int i = 1; i <= 4; i++) {
            RecommendationOption option = new RecommendationOption();
            option.setStrategyName("Phương án cân bằng " + i);
            option.setDescription("Gợi ý thực đơn cân bằng dinh dưỡng giữa món chính, món nem kèm và đồ uống giải khát (Lựa chọn " + i + ")");
            
            List<FoodRecommendation> foods = new ArrayList<>();
            double total = 0;

            int mainOffset = i - 1;
            int sideOffset = i;
            int drinkOffset = i + 1;

            if (!mains.isEmpty()) {
                Food m = mains.get(mainOffset % mains.size());
                if (total + m.getPrice() * people <= budget) {
                    addOrIncrement(foods, m, people);
                    total += m.getPrice() * people;
                }
            }
            if (!drinks.isEmpty()) {
                Food d = drinks.get(drinkOffset % drinks.size());
                if (total + d.getPrice() * people <= budget) {
                    addOrIncrement(foods, d, people);
                    total += d.getPrice() * people;
                }
            }
            if (!sides.isEmpty()) {
                Food s = sides.get(sideOffset % sides.size());
                if (total + s.getPrice() * people <= budget) {
                    addOrIncrement(foods, s, people);
                    total += s.getPrice() * people;
                }
            }

            // Fill budget
            for (Food f : allFoods) {
                if (total + f.getPrice() <= budget) {
                    addOrIncrement(foods, f, 1);
                    total += f.getPrice();
                }
            }

            option.setFoods(foods);
            option.setTotalPrice(total);
            options.add(option);
        }

        return options;
    }
    
    private void addOrIncrement(List<FoodRecommendation> list, Food food, int quantity) {
        FoodRecommendation existing = list.stream()
            .filter(f -> f.getFoodId().equals(food.getId()))
            .findFirst()
            .orElse(null);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
        } else {
            list.add(new FoodRecommendation(food.getId(), food.getName(), food.getPrice(), food.getCategory(), quantity));
        }
    }
    
    private String generateFallbackResponse(BudgetRecommendationRequest request) {
        return "{}";
    }
}
