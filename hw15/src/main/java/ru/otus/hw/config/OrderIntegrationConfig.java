package ru.otus.hw.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.dsl.IntegrationFlow;
import ru.otus.hw.domain.Order;
import ru.otus.hw.domain.OrderItem;

import java.util.List;

@Configuration
@EnableIntegration
public class OrderIntegrationConfig {

    @Bean
    public IntegrationFlow orderProcessingFlow() {
        return IntegrationFlow
                .from("orderInputChannel")
                .split(Order.class, Order::getItems)
                .<OrderItem, OrderItem>transform(item -> {
                    item.setPrice(item.getPrice() * item.getQuantity());
                    return item;
                })
                .aggregate(a -> a
                        .correlationStrategy(msg -> msg.getHeaders().get("correlationId"))
                        .releaseStrategy(g -> g.size() == 2)
                        .outputProcessor(g -> {
                            List<OrderItem> items = g.getMessages().stream()
                                    .map(m -> (OrderItem) m.getPayload())
                                    .toList();
                            Order order = new Order();
                            order.setOrderId("AGG-" + items.get(0).getItemId());
                            order.setItems(items);
                            order.setStatus("PROCESSED");
                            return order;
                        }))
                .get();
    }
}
