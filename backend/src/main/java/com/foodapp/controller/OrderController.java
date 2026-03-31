package com.foodapp.controller;

import com.foodapp.entity.PaymentMethod;
import com.foodapp.security.JwtPrincipal;
import com.foodapp.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/orders", produces = MediaType.APPLICATION_JSON_VALUE)
public class OrderController {
  private static final Logger log = LoggerFactory.getLogger(OrderController.class);

  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @PostMapping
  public OrderService.PlaceOrderResponse placeOrder(@RequestBody @Valid CreateOrderRequest request) {
    Long userId = currentUserId();
    log.info("Place order userId={} itemsCount={}", userId, request.items().size());

    List<OrderService.OrderLine> lines = request.items().stream()
        .map(i -> new OrderService.OrderLine(i.menuItemId(), i.quantity()))
        .toList();

    return orderService.placeOrder(userId, request.paymentMethod(), lines);
  }

  @PostMapping("/{orderId}/cancel")
  public OrderService.CancelOrderResponse cancelOrder(@PathVariable Long orderId) {
    Long userId = currentUserId();
    log.info("Cancel order userId={} orderId={}", userId, orderId);
    return orderService.cancelOrder(userId, orderId);
  }

  @GetMapping
  public List<OrderService.OrderSummaryDto> orderHistory() {
    Long userId = currentUserId();
    return orderService.getOrderHistory(userId);
  }

  @GetMapping("/{orderId}")
  public OrderService.OrderDetailDto orderDetail(@PathVariable Long orderId) {
    Long userId = currentUserId();
    return orderService.getOrderDetail(userId, orderId);
  }

  private Long currentUserId() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || auth.getPrincipal() == null) {
      throw new RuntimeException("Missing authentication");
    }
    Object principal = auth.getPrincipal();
    if (principal instanceof JwtPrincipal jp) {
      return jp.getUserId();
    }
    throw new RuntimeException("Invalid authentication principal");
  }

  public record CreateOrderRequest(
      @NotNull List<@Valid OrderLineRequest> items,
      @NotNull PaymentMethod paymentMethod
  ) {
  }

  public record OrderLineRequest(
      @NotNull Long menuItemId,
      @Min(1) int quantity
  ) {
  }
}

