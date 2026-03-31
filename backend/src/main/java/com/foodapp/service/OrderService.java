package com.foodapp.service;

import com.foodapp.entity.*;
import com.foodapp.exception.BadRequestException;
import com.foodapp.exception.InsufficientStockException;
import com.foodapp.exception.InvalidOrderStateException;
import com.foodapp.exception.NotFoundException;
import com.foodapp.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
  private final com.foodapp.repo.UserRepository userRepository;
  private final OrderRepository orderRepository;
  private final OrderItemRepository orderItemRepository;
  private final MenuItemRepository menuItemRepository;

  public OrderService(
      com.foodapp.repo.UserRepository userRepository,
      OrderRepository orderRepository,
      OrderItemRepository orderItemRepository,
      MenuItemRepository menuItemRepository
  ) {
    this.userRepository = userRepository;
    this.orderRepository = orderRepository;
    this.orderItemRepository = orderItemRepository;
    this.menuItemRepository = menuItemRepository;
  }

  @Transactional
  public PlaceOrderResponse placeOrder(Long userId, PaymentMethod paymentMethod, List<OrderLine> lines) {
    User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found."));
    return placeOrderInternal(user, paymentMethod, lines);
  }

  @Transactional
  private PlaceOrderResponse placeOrderInternal(User user, PaymentMethod paymentMethod, List<OrderLine> lines) {
    if (lines == null || lines.isEmpty()) {
      throw new BadRequestException("Cart cannot be empty.");
    }
    if (paymentMethod == null) {
      throw new BadRequestException("Payment method is required.");
    }

    BigDecimal total = BigDecimal.ZERO;
    List<MenuItemSnapshot> snapshots = new ArrayList<>();
    for (OrderLine line : lines) {
      if (line.quantity() <= 0) {
        throw new BadRequestException("Quantity must be greater than 0.");
      }
      MenuItem item = menuItemRepository.findByIdForUpdate(line.menuItemId());
      if (item.getStockQuantity() < line.quantity()) {
        throw new InsufficientStockException("Insufficient stock for: " + item.getName());
      }
      item.setStockQuantity(item.getStockQuantity() - line.quantity());
      BigDecimal unit = item.getPrice();
      total = total.add(unit.multiply(BigDecimal.valueOf(line.quantity())));
      snapshots.add(new MenuItemSnapshot(item, line.quantity(), unit));
    }

    Order order = new Order();
    order.setUser(user);
    order.setStatus(OrderStatus.CONFIRMED);
    order.setPaymentMethod(paymentMethod);
    order.setTotalPrice(total);
    order.setCreatedAt(Instant.now());

    orderRepository.save(order);

    for (MenuItemSnapshot snap : snapshots) {
      OrderItem oi = new OrderItem();
      oi.setOrder(order);
      oi.setMenuItem(snap.menuItem());
      oi.setQuantity(snap.quantity());
      oi.setUnitPrice(snap.unitPrice());
      oi.setLineTotal(snap.unitPrice().multiply(BigDecimal.valueOf(snap.quantity())));
      orderItemRepository.save(oi);
    }

    List<OrderItem> savedItems = orderItemRepository.findAllByOrder_Id(order.getId());
    return toPlaceOrderResponse(order, savedItems);
  }

  @Transactional
  public CancelOrderResponse cancelOrder(Long userId, Long orderId) {
    User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found."));
    Order order = orderRepository.findByIdAndUser_Id(orderId, userId)
        .orElseThrow(() -> new NotFoundException("Order not found."));

    if (order.getStatus() != OrderStatus.CONFIRMED) {
      throw new InvalidOrderStateException("Only CONFIRMED orders can be cancelled.");
    }

    List<OrderItem> items = orderItemRepository.findAllByOrder_Id(orderId);
    for (OrderItem oi : items) {
      MenuItem menu = menuItemRepository.findByIdForUpdate(oi.getMenuItem().getId());
      menu.setStockQuantity(menu.getStockQuantity() + oi.getQuantity());
    }

    order.setStatus(OrderStatus.CANCELLED);
    orderRepository.save(order);

    List<OrderItem> refreshed = orderItemRepository.findAllByOrder_Id(orderId);
    return toCancelResponse(order, refreshed);
  }

  public List<OrderSummaryDto> getOrderHistory(Long userId) {
    return orderRepository.findAllByUser_IdOrderByCreatedAtDesc(userId).stream()
        .map(o -> new OrderSummaryDto(
            o.getId(),
            o.getStatus(),
            o.getPaymentMethod(),
            o.getTotalPrice(),
            o.getCreatedAt()
        )).toList();
  }

  public OrderDetailDto getOrderDetail(Long userId, Long orderId) {
    Order order = orderRepository.findByIdAndUser_Id(orderId, userId)
        .orElseThrow(() -> new NotFoundException("Order not found."));
    List<OrderItem> items = orderItemRepository.findAllByOrder_Id(orderId);

    List<OrderLineDetailDto> details = items.stream().map(oi -> new OrderLineDetailDto(
        oi.getMenuItem().getId(),
        oi.getMenuItem().getName(),
        oi.getQuantity(),
        oi.getUnitPrice(),
        oi.getLineTotal()
    )).toList();

    return new OrderDetailDto(
        order.getId(),
        order.getStatus(),
        order.getPaymentMethod(),
        order.getTotalPrice(),
        order.getCreatedAt(),
        details
    );
  }

  private PlaceOrderResponse toPlaceOrderResponse(Order order, List<OrderItem> items) {
    List<OrderLineDetailDto> details = items.stream().map(oi -> new OrderLineDetailDto(
        oi.getMenuItem().getId(),
        oi.getMenuItem().getName(),
        oi.getQuantity(),
        oi.getUnitPrice(),
        oi.getLineTotal()
    )).toList();

    return new PlaceOrderResponse(
        order.getId(),
        order.getStatus(),
        order.getPaymentMethod(),
        order.getTotalPrice(),
        order.getCreatedAt(),
        details
    );
  }

  private CancelOrderResponse toCancelResponse(Order order, List<OrderItem> items) {
    // For MVP: return same details payload shape
    List<OrderLineDetailDto> details = items.stream().map(oi -> new OrderLineDetailDto(
        oi.getMenuItem().getId(),
        oi.getMenuItem().getName(),
        oi.getQuantity(),
        oi.getUnitPrice(),
        oi.getLineTotal()
    )).toList();

    return new CancelOrderResponse(
        order.getId(),
        order.getStatus(),
        order.getPaymentMethod(),
        order.getTotalPrice(),
        order.getCreatedAt(),
        details
    );
  }

  public record OrderLine(Long menuItemId, int quantity) {
  }

  public record OrderSummaryDto(
      Long orderId,
      OrderStatus status,
      PaymentMethod paymentMethod,
      BigDecimal totalPrice,
      Instant createdAt
  ) {
  }

  public record OrderLineDetailDto(
      Long menuItemId,
      String menuItemName,
      int quantity,
      BigDecimal unitPrice,
      BigDecimal lineTotal
  ) {
  }

  public record PlaceOrderResponse(
      Long orderId,
      OrderStatus status,
      PaymentMethod paymentMethod,
      BigDecimal totalPrice,
      Instant createdAt,
      List<OrderLineDetailDto> items
  ) {
  }

  public record CancelOrderResponse(
      Long orderId,
      OrderStatus status,
      PaymentMethod paymentMethod,
      BigDecimal totalPrice,
      Instant createdAt,
      List<OrderLineDetailDto> items
  ) {
  }

  public record OrderDetailDto(
      Long orderId,
      OrderStatus status,
      PaymentMethod paymentMethod,
      BigDecimal totalPrice,
      Instant createdAt,
      List<OrderLineDetailDto> items
  ) {
  }

  private record MenuItemSnapshot(MenuItem menuItem, int quantity, BigDecimal unitPrice) {
  }
}

