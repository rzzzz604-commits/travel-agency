package kz.travel.model;

// Счёт. Создаётся внутри бронирования и отдельно от него не нужен (композиция)
public class Invoice {
    private final long pricePerPerson;
    private final int peopleCount;
    private final int discountPercent;

    public Invoice(long pricePerPerson, int peopleCount, int discountPercent) {
        this.pricePerPerson = pricePerPerson;
        this.peopleCount = peopleCount;
        this.discountPercent = discountPercent;
    }

    public long getPricePerPerson() {
        return pricePerPerson;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public long getTotal() {
        long sum = pricePerPerson * peopleCount;
        return sum - sum * discountPercent / 100;
    }
}
