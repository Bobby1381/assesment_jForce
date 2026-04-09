package com.FebSec.dto;

import lombok.Data;

@Data
public class CartItemResponse {
    private Long productId;
    private String productName;
    private Double price;
    private int quantity;
    private String imageUrl;
}
