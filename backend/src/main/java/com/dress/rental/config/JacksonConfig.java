package com.dress.rental.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Jackson 配置 - 确保时间格式正确
 */
@Configuration
public class JacksonConfig {

    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final String DATE_PATTERN = "yyyy-MM-dd";

    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        
        // 创建 JavaTimeModule 并配置时间格式
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        
        // LocalDateTime 序列化
        javaTimeModule.addSerializer(LocalDateTime.class, 
            new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(DATE_TIME_PATTERN)));
        
        // LocalDateTime 反序列化 - 支持多种格式
        javaTimeModule.addDeserializer(LocalDateTime.class, new JsonDeserializer<LocalDateTime>() {
            @Override
            public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                String value = p.getValueAsString();
                if (value == null || value.isEmpty()) {
                    return null;
                }
                // 尝试解析 ISO 8601 格式 (带 Z 或时区)
                if (value.contains("T")) {
                    try {
                        // 处理 UTC 时间格式: 2026-02-11T16:00:00.000Z
                        if (value.endsWith("Z")) {
                            Instant instant = Instant.parse(value);
                            return LocalDateTime.ofInstant(instant, ZoneId.of("Asia/Shanghai"));
                        }
                        // 处理 ISO 格式: 2026-02-11T16:00:00
                        return LocalDateTime.parse(value, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                    } catch (DateTimeParseException e) {
                        // 忽略，尝试下一种格式
                    }
                }
                // 尝试解析标准格式: yyyy-MM-dd HH:mm:ss
                return LocalDateTime.parse(value, DateTimeFormatter.ofPattern(DATE_TIME_PATTERN));
            }
        });
        
        // LocalDate 序列化
        javaTimeModule.addSerializer(LocalDate.class, 
            new LocalDateSerializer(DateTimeFormatter.ofPattern(DATE_PATTERN)));
        
        // LocalDate 反序列化 - 支持多种格式
        javaTimeModule.addDeserializer(LocalDate.class, new JsonDeserializer<LocalDate>() {
            @Override
            public LocalDate deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                String value = p.getValueAsString();
                if (value == null || value.isEmpty()) {
                    return null;
                }
                // 尝试解析 ISO 8601 格式 (带 T 和可能带 Z 或时区)
                if (value.contains("T")) {
                    try {
                        // 处理 UTC 时间格式: 2026-02-11T16:00:00.000Z
                        if (value.endsWith("Z")) {
                            Instant instant = Instant.parse(value);
                            return instant.atZone(ZoneId.of("Asia/Shanghai")).toLocalDate();
                        }
                        // 处理 ISO 格式: 2026-02-11T16:00:00
                        return LocalDateTime.parse(value, DateTimeFormatter.ISO_LOCAL_DATE_TIME).toLocalDate();
                    } catch (DateTimeParseException e) {
                        // 忽略，尝试下一种格式
                    }
                }
                // 尝试解析标准格式: yyyy-MM-dd
                try {
                    return LocalDate.parse(value, DateTimeFormatter.ofPattern(DATE_PATTERN));
                } catch (DateTimeParseException e) {
                    // 尝试 ISO 日期格式
                    return LocalDate.parse(value, DateTimeFormatter.ISO_LOCAL_DATE);
                }
            }
        });
        
        objectMapper.registerModule(javaTimeModule);
        
        // 禁用将日期写为时间戳
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        // 忽略未知属性，防止前端发送多余字段导致反序列化失败
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        
        return objectMapper;
    }
}
