package br.com.microservices.orderservice.service;

import br.com.microservices.orderservice.client.ProductFeignClient;
import br.com.microservices.orderservice.dto.request.OrderItemRequest;
import br.com.microservices.orderservice.dto.request.OrderRequest;
import br.com.microservices.orderservice.dto.response.OrderItemResponse;
import br.com.microservices.orderservice.dto.response.OrderResponse;
import br.com.microservices.orderservice.dto.response.ProductResponse;
import br.com.microservices.orderservice.entity.Order;
import br.com.microservices.orderservice.entity.OrderItem;
import br.com.microservices.orderservice.enums.OrderStatus;
import br.com.microservices.orderservice.exception.OrderNotFoundException;
import br.com.microservices.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductFeignClient productFeignClient;
    //private final ProductRestClient productRestClient;
    public List<OrderResponse> getAllOrders(){
        return orderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request){
        Order order = new Order();
        order.setUserId(request.userId());
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest:request.items()) {

            ProductResponse product = productFeignClient.getProductById(itemRequest.productId());
            OrderItem item = new OrderItem();

            item.setProductId(itemRequest.productId());
            item.setQuantity(itemRequest.quantity());
            BigDecimal unitPrice = product.price();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(itemRequest.quantity()));
            item.setUnitPrice(unitPrice);
            item.setLineTotal(lineTotal);
            order.addItem(item);

            totalAmount=totalAmount.add(lineTotal);
        }
        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);
        return mapToResponse(savedOrder);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long id, OrderStatus status){
        Order order = orderRepository.findById(id)
                .orElseThrow(()-> new OrderNotFoundException("Order not found with ID: "+id));
        order.setStatus(status);
        return mapToResponse(order);
    }

    public OrderResponse getOrderById(Long id){
        Order order = orderRepository.findById(id)
                .orElseThrow(()-> new OrderNotFoundException("Order not found with ID: "+id));
        return mapToResponse(order);
    }
    private OrderResponse mapToResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getProductId(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getLineTotal()
                ))
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                itemResponses,
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}
