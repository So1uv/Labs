package com.clinic.admin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
class LoadTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void massPatientCreation_performanceTest() throws Exception {
        int totalRequests = 100;
        int successCount = 0;
        long totalTime = 0;

        System.out.println("=== ТЕСТ ПРОФІЛЮВАННЯ: масове створення пацієнтів ===");
        System.out.printf("Кількість запитів: %d%n", totalRequests);
        System.out.println("------------------------------------------------------");

        for (int i = 1; i <= totalRequests; i++) {
            long start = System.currentTimeMillis();

            var result = mockMvc.perform(post("/patients")
                    .param("fullName", "Пацієнт Тестовий " + i)
                    .param("phone", "+38050" + String.format("%07d", i))
                    .param("email", "patient" + i + "@clinic.ua")
                    .param("diagnosis", "Тест навантаження #" + i))
                    .andReturn();

            long elapsed = System.currentTimeMillis() - start;
            totalTime += elapsed;

            if (result.getResponse().getStatus() == 302) {
                successCount++;
            }

            if (i % 10 == 0) {
                System.out.printf("  Оброблено: %3d / %d | Поточний час: %3d мс | " +
                        "Середній: %.1f мс%n",
                        i, totalRequests, elapsed, (double) totalTime / i);
            }
        }

        System.out.println("------------------------------------------------------");
        System.out.printf("Результати:%n");
        System.out.printf("  Всього запитів:       %d%n", totalRequests);
        System.out.printf("  Успішних (HTTP 302):  %d%n", successCount);
        System.out.printf("  Загальний час:        %d мс%n", totalTime);
        System.out.printf("  Середній час запиту:  %.2f мс%n", (double) totalTime / totalRequests);
        System.out.printf("  Пропускна здатність:  %.1f запитів/сек%n",
                totalRequests / (totalTime / 1000.0));
        System.out.println("======================================================");
    }

    @Test
    void patientSearch_performanceTest() throws Exception {
        // Спочатку додаємо кілька пацієнтів
        for (int i = 1; i <= 20; i++) {
            mockMvc.perform(post("/patients")
                    .param("fullName", "Іванов Тест " + i)
                    .param("phone", "+38067" + String.format("%07d", i))
                    .param("email", "ivanov" + i + "@test.ua")
                    .param("diagnosis", "Діагноз " + i));
        }

        int searchRequests = 50;
        long totalTime = 0;

        System.out.println("=== ТЕСТ ПРОФІЛЮВАННЯ: пошук пацієнтів ===");

        for (int i = 0; i < searchRequests; i++) {
            long start = System.currentTimeMillis();
            mockMvc.perform(get("/").param("keyword", "Іванов"));
            totalTime += System.currentTimeMillis() - start;
        }

        System.out.printf("Пошук (%d запитів): середній час = %.2f мс, " +
                "пропускна здатність = %.1f запитів/сек%n",
                searchRequests,
                (double) totalTime / searchRequests,
                searchRequests / (totalTime / 1000.0));
    }
}
