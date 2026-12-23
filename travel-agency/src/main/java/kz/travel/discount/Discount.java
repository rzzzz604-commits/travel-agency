package kz.travel.discount;

// Паттерн Strategy: у каждой скидки своё правило
public interface Discount {
    int getPercent(int peopleCount, int clientBookings);
}
