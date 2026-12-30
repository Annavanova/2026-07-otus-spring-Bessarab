package ru.otus.hw.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.integration.test.context.SpringIntegrationTest;
import ru.otus.hw.domain.Order;
import ru.otus.hw.domain.OrderItem;
import ru.otus.hw.gateway.OrderGateway;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@SpringIntegrationTest
class OrderIntegrationTest {
    @Autowired
    private OrderGateway orderGateway;

    @Test
    void shouldSplitTransformAndAggregateOrder() {
        OrderItem item1 = new OrderItem("I-1", "PROD-A", 2, 10.0);
        OrderItem item2 = new OrderItem("I-2", "PROD-B", 3, 5.0);

        Order order = new Order();
        order.setOrderId("ORD-001");
        order.setItems(List.of(item1, item2));
        order.setStatus("PENDING");

        Order result = orderGateway.processOrder(order);

        assertThat(result)
                .as("Агрегатор должен вернуть Order, а не null")
                .isNotNull();
        assertThat(result.getStatus()).isEqualTo("PROCESSED");
        assertThat(result.getItems()).hasSize(2);
        assertThat(result.getOrderId()).isEqualTo("AGG-I-1");

        // transformer пересчитал price = price * quantity
        assertThat(result.getItems())
                .extracting(OrderItem::getItemId, OrderItem::getPrice)
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple("I-1", 20.0),
                        org.assertj.core.groups.Tuple.tuple("I-2", 15.0)
                );
    }

}