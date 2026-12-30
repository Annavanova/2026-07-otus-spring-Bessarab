package ru.otus.hw.domain;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class Order {
    private String orderId;
    private List<OrderItem> items;
    private String status;
}
