package com.FebSec.Model;

import lombok.Data;

public enum OrderStatus {
    PLACED,
    CONFIRMED,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    PENDING
}
