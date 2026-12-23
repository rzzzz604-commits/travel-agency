package kz.travel.discount;

// Скидка 10% для группы от 5 человек
public class GroupDiscount implements Discount {
    @Override
    public int getPercent(int peopleCount, int clientBookings) {
        return peopleCount >= 5 ? 10 : 0;
    }
}
