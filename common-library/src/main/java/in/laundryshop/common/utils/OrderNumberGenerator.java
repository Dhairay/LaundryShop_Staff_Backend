package in.laundryshop.common.utils;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;

public class OrderNumberGenerator {
    private static final AtomicLong COUNTER = new AtomicLong(0);

    public static String generateOrderNumber() {
        int year = LocalDate.now().getYear();
        long seq = 100000L + (System.currentTimeMillis() / 1000 % 800000L) + (COUNTER.incrementAndGet() % 1000L);
        return String.format("ORD-%d-%06d", year, seq);
    }

    public static String generateTaskNumber(String prefix) {
        int year = LocalDate.now().getYear();
        long seq = 100000L + (System.currentTimeMillis() / 1000 % 800000L) + (COUNTER.incrementAndGet() % 1000L);
        return String.format("%s-%d-%06d", prefix, year, seq);
    }
}
