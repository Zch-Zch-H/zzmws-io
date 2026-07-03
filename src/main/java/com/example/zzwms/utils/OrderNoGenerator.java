package com.example.zzwms.utils;

import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class OrderNoGenerator {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static long sequence = 0;

    public synchronized String generate(String prefix) {
        sequence++;
        if (sequence > 9999) sequence = 0;
        return prefix + LocalDateTime.now().format(FORMATTER) + String.format("%04d", sequence % 10000);
    }

    public String inboundNo() { return generate("IN"); }
    public String outboundNo() { return generate("OUT"); }
    public String taskNo() { return generate("INV"); }
}
