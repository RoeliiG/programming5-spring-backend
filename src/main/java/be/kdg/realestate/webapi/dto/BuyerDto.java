package be.kdg.realestate.webapi.dto;

public record BuyerDto(int id, String name, int totalPurchases, double avgSpending, String buyerType) {
}
