package ru.otus.hw;

import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import ru.otus.hw.domain.Order;
import ru.otus.hw.domain.OrderItem;
import ru.otus.hw.gateway.OrderGateway;

import java.util.List;

@ShellComponent
public class OrderShellCommands {
    private final OrderGateway orderGateway;

    public OrderShellCommands(OrderGateway orderGateway) {
        this.orderGateway = orderGateway;
    }

    @ShellMethod(key = "check-order", value = "Проверить EIP-поток: split -> transform -> aggregate")
    public String checkOrder() {
        OrderItem item1 = new OrderItem("I-1", "PROD-A", 2, 10.0);
        OrderItem item2 = new OrderItem("I-2", "PROD-B", 3, 5.0);

        Order order = new Order();
        order.setOrderId("ORD-001");
        order.setItems(List.of(item1, item2));
        order.setStatus("PENDING");

        Order result = orderGateway.processOrder(order);

        StringBuilder sb = new StringBuilder();
        sb.append("status=").append(result.getStatus()).append("\n");
        result.getItems().forEach(i ->
                sb.append("item ").append(i.getItemId())
                        .append(" price=").append(i.getPrice())
                        .append(" qty=").append(i.getQuantity()).append("\n"));
        return sb.toString();
    }
}
