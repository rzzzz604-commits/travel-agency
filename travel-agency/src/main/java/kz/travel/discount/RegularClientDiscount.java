package kz.travel.discount;

// Скидка 5% постоянному клиенту, у которого уже есть 2 брони или больше
public class RegularClientDiscount implements Discount {
    @Override
    public int getPercent(int peopleCount, int clientBookings) {
        return clientBookings >= 2 ? 5 : 0;
    }
}
