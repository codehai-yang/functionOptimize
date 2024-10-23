package com.example.textcheck;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@SpringBootTest
class TextCheckApplicationTests {

    @Test
    void contextLoads() {
        List<String> items = Arrays.asList("apple", "banana", "apple", "orange", "banana", "grape");
        // 使用Stream和distinct()去重
        List<String> distinctItems = items.stream()
                .distinct().collect(Collectors.toList());
        System.out.println("Distinct items: " + distinctItems);
    }

}
