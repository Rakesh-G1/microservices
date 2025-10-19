package com.springtechie.order_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.springtechie.order_service.dto.OrderRequest;
import com.springtechie.order_service.service.OrderService;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String placeOrder(@RequestBody OrderRequest orderRequest){
        orderService.placeOrder(orderRequest);
        return "Order placed successfully";
    }

}
