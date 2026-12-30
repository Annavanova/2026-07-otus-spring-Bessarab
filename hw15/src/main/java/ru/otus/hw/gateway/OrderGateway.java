package ru.otus.hw.gateway;

import org.springframework.integration.annotation.Gateway;
import org.springframework.integration.annotation.MessagingGateway;
import ru.otus.hw.domain.Order;

@MessagingGateway(defaultRequestChannel = "orderInputChannel", defaultReplyTimeout = "5000")
public interface OrderGateway {
    @Gateway(requestChannel = "orderInputChannel")
    Order processOrder(Order order);
}
