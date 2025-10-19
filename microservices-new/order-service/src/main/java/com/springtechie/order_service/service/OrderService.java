package com.springtechie.order_service.service;

import com.springtechie.order_service.dto.InventoryResponse;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import com.springtechie.order_service.dto.OrderLineItemsDto;
import com.springtechie.order_service.dto.OrderRequest;
import com.springtechie.order_service.model.Order;
import com.springtechie.order_service.model.OrderLineItems;
import com.springtechie.order_service.repository.OrderRepository;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

//import static jdk.jfr.internal.EventWriterKey.block;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;

    private final WebClient.Builder webClientBuilder;

    public OrderService(OrderRepository orderRepository, WebClient.Builder webClientBuilder) {
        this.orderRepository = orderRepository;
        this.webClientBuilder = webClientBuilder;
    }

    public void placeOrder(OrderRequest orderRequest){
       Order order=new Order();
       order.setOrderNumber(UUID.randomUUID().toString());

       List<OrderLineItems> orderLineItems=orderRequest.getOrderLineItemsDtoList()
               .stream()
               .map(orderLineItemsDto ->mapToDto(orderLineItemsDto)).toList();

       order.setOrderLineItemsList(orderLineItems);

       List<String> skuCodes=order.getOrderLineItemsList().stream()
               .map(OrderLineItems::getSkuCode)
               .toList();

       //call inventory service ,and place order if product is in stock
        InventoryResponse[] inventoryResponseArray=webClientBuilder.build().get()
                .uri("http://inventory-service/api/inventory",
                        uriBuilder -> uriBuilder.queryParam("skuCode", skuCodes).build())
                .retrieve()
                .bodyToMono(InventoryResponse[].class)
                .block();

           boolean AllProductsInStock= Arrays.stream(inventoryResponseArray).allMatch(InventoryResponse::isInStock);
        if(AllProductsInStock) {
            orderRepository.save(order);
        }
        else{
            throw new IllegalArgumentException("product is not in stock please try again later");
        }

   }

    private OrderLineItems mapToDto(OrderLineItemsDto orderLineItemsDto) {
        OrderLineItems orderLineItems=new OrderLineItems();
        orderLineItems.setPrice(orderLineItemsDto.getPrice());
        orderLineItems.setQuantity(orderLineItemsDto.getQuantity());
        orderLineItems.setSkuCode(orderLineItemsDto.getSkuCode());
        orderLineItems.setPrice(orderLineItemsDto.getPrice());
        return orderLineItems;
    }
}
