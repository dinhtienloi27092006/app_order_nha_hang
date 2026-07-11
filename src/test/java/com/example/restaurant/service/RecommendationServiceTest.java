package com.example.restaurant.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.restaurant.dto.BudgetRecommendationRequest;
import com.example.restaurant.dto.BudgetRecommendationResponse;
import com.example.restaurant.dto.RecommendationOption;
import com.example.restaurant.entity.Food;
import com.example.restaurant.repository.FoodRepository;

@ExtendWith(MockitoExtension.class)
public class RecommendationServiceTest {

    @Mock
    private FoodRepository foodRepository;

    @InjectMocks
    private RecommendationService recommendationService;

    private List<Food> mockFoods;

    @BeforeEach
    public void setUp() {
        Food f1 = new Food();
        f1.setId(1);
        f1.setName("Bún chả truyền thống");
        f1.setPrice(50000);
        f1.setCategory("Món chính");

        Food f2 = new Food();
        f2.setId(2);
        f2.setName("Nem cua bể");
        f2.setPrice(35000);
        f2.setCategory("Món thêm");

        Food f3 = new Food();
        f3.setId(3);
        f3.setName("Trà tắc");
        f3.setPrice(10000);
        f3.setCategory("Nước uống");

        mockFoods = Arrays.asList(f1, f2, f3);
        
        // Set values for @Value fields
        ReflectionTestUtils.setField(recommendationService, "openaiApiKey", "invalid-key-for-testing");
        ReflectionTestUtils.setField(recommendationService, "model", "gpt-4o-mini");
    }

    @Test
    public void testGetRecommendationsFallback() {
        when(foodRepository.findAll()).thenReturn(mockFoods);

        BudgetRecommendationRequest request = new BudgetRecommendationRequest();
        request.setBudget(100000);
        request.setNumberOfPeople(2);

        BudgetRecommendationResponse response = recommendationService.getRecommendations(request);

        assertNotNull(response);
        assertEquals(100000, response.getBudget());
        assertEquals(4, response.getOptions().size());
        
        // Kiểm tra xem các tùy chọn fallback có hợp lệ không
        RecommendationOption opt1 = response.getOptions().get(0);
        assertEquals("Phương án cân bằng 1", opt1.getStrategyName());
        assertTrue(opt1.getTotalPrice() <= 100000);

        RecommendationOption opt3 = response.getOptions().get(2);
        assertEquals("Phương án cân bằng 3", opt3.getStrategyName());
        assertTrue(opt3.getTotalPrice() <= 100000);
    }

    @Test
    public void testFindFoodByName() throws Exception {
        Method method = RecommendationService.class.getDeclaredMethod("findFoodByName", String.class, List.class);
        method.setAccessible(true);

        // Test 1: Khớp chính xác
        Food result1 = (Food) method.invoke(recommendationService, "Bún chả truyền thống", mockFoods);
        assertNotNull(result1);
        assertEquals(1, result1.getId());

        // Test 2: Khớp không phân biệt hoa thường
        Food result2 = (Food) method.invoke(recommendationService, "nem cua bể", mockFoods);
        assertNotNull(result2);
        assertEquals(2, result2.getId());

        // Test 3: Khớp tương đối (chứa từ khóa)
        Food result3 = (Food) method.invoke(recommendationService, "Bún chả", mockFoods);
        assertNotNull(result3);
        assertEquals(1, result3.getId());

        // Test 4: Khớp tương đối ngược lại (AI trả về dài hơn tên DB)
        Food result4 = (Food) method.invoke(recommendationService, "Trà tắc nha đam", mockFoods);
        assertNotNull(result4);
        assertEquals(3, result4.getId()); // Trà tắc nha đam chứa Trà tắc

        // Test 5: Không khớp
        Food result5 = (Food) method.invoke(recommendationService, "Phở bò", mockFoods);
        assertNull(result5);
    }

    @Test
    public void testParseAIResponse() throws Exception {
        Method method = RecommendationService.class.getDeclaredMethod("parseAIResponse", String.class, BudgetRecommendationRequest.class, List.class);
        method.setAccessible(true);

        // Chuỗi JSON mẫu trả về từ AI (với cấu trúc mới hỗ trợ quantity và tên khớp tương đối)
        String json = "{\n" +
                "  \"strategies\": [\n" +
                "    {\n" +
                "      \"name\": \"Chiến lược cân bằng\",\n" +
                "      \"description\": \"Ăn nhẹ nhàng\",\n" +
                "      \"recommended_foods\": [\n" +
                "        { \"name\": \"Bún chả\", \"quantity\": 2 },\n" +
                "        { \"name\": \"Trà tắc\", \"quantity\": 1 }\n" +
                "      ],\n" +
                "      \"reason\": \"Ngon miệng\"\n" +
                "    }\n" +
                "  ]\n" +
                "}";

        BudgetRecommendationRequest request = new BudgetRecommendationRequest(150000, 2, "balance");
        @SuppressWarnings("unchecked")
        List<RecommendationOption> options = (List<RecommendationOption>) method.invoke(recommendationService, json, request, mockFoods);

        assertNotNull(options);
        assertEquals(1, options.size());
        RecommendationOption opt = options.get(0);
        assertEquals("Chiến lược cân bằng", opt.getStrategyName());
        assertEquals(2, opt.getFoods().size());
        
        // 2 Bún chả truyền thống (50k * 2 = 100k) + 1 Trà tắc (10k * 1 = 10k) = 110k
        assertEquals(110000.0, opt.getTotalPrice());
        assertEquals(2, opt.getFoods().get(0).getQuantity());
        assertEquals("Bún chả truyền thống", opt.getFoods().get(0).getFoodName());
    }
}
