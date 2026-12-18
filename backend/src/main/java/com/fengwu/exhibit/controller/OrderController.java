package com.fengwu.exhibit.controller;

import com.fengwu.exhibit.entity.SalesOrder;
import com.fengwu.exhibit.entity.Product;
import com.fengwu.exhibit.repository.SalesOrderRepository;
import com.fengwu.exhibit.repository.ProductRepository;
import com.fengwu.exhibit.repository.CartItemRepository;
import com.fengwu.exhibit.repository.ShippingAddressRepository;
import com.fengwu.exhibit.entity.ShippingAddress;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final SalesOrderRepository repository;
    private final ProductRepository products;
    private final CartItemRepository cart;
    private final ShippingAddressRepository addresses;
    public OrderController(SalesOrderRepository repository, ProductRepository products, CartItemRepository cart,
                           ShippingAddressRepository addresses) {
        this.repository = repository; this.products = products; this.cart = cart; this.addresses = addresses;
    }
    @GetMapping public List<SalesOrder> list() { return repository.findAll(); }
    @GetMapping("/user/{userId}") public List<SalesOrder> forUser(@PathVariable Long userId) {
        return repository.findAll().stream().filter(order -> userId.equals(order.getUserId())).toList();
    }
    @GetMapping("/{id}") public SalesOrder get(@PathVariable Long id) { return repository.findById(id).orElseThrow(); }
    @PostMapping public SalesOrder create(@RequestBody SalesOrder order) {
        if (order.getOrderNo() == null) order.setOrderNo("FW" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        return repository.save(order);
    }
    @PutMapping("/{id}") public SalesOrder update(@PathVariable Long id, @RequestBody SalesOrder order) { order.setId(id); return repository.save(order); }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { repository.deleteById(id); }
    @Transactional
    @PostMapping("/checkout")
    public List<SalesOrder> checkout(@RequestBody CheckoutRequest request) {
        if (request.items() == null || request.items().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "购物车为空");
        if (request.userId() == null || request.addressId() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请提供用户和收货地址");
        ShippingAddress address = addresses.findById(request.addressId())
                .filter(item -> request.userId().equals(item.getUserId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "收货地址无效"));
        return request.items().stream().map(item -> {
            Product product = products.findById(item.productId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "商品不存在"));
            int quantity = Math.max(1, item.quantity());
            if (product.getStock() < quantity)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, product.getName() + "库存不足");
            product.setStock(product.getStock() - quantity);
            products.save(product);
            SalesOrder order = new SalesOrder();
            order.setOrderNo("FW" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
            order.setUserId(request.userId());
            order.setAddressId(address.getId());
            order.setProductId(product.getId());
            order.setQuantity(quantity);
            order.setAmount(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
            order.setStatus("PENDING_PAY");
            return repository.save(order);
        }).toList();
    }
    @PutMapping("/{id}/pay")
    public SalesOrder pay(@PathVariable Long id) {
        SalesOrder order = repository.findById(id).orElseThrow();
        order.setStatus("PAID"); return repository.save(order);
    }
    @PutMapping("/{id}/ship")
    public SalesOrder ship(@PathVariable Long id) {
        SalesOrder order = repository.findById(id).orElseThrow();
        order.setStatus("SHIPPED"); return repository.save(order);
    }
    @PutMapping("/{id}/complete")
    public SalesOrder complete(@PathVariable Long id) {
        SalesOrder order = repository.findById(id).orElseThrow();
        order.setStatus("COMPLETED"); return repository.save(order);
    }
    public record CheckoutItem(Long productId, Integer quantity) {}
    public record CheckoutRequest(Long userId, Long addressId, List<CheckoutItem> items) {}
}
