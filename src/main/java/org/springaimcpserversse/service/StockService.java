package org.springaimcpserversse.service;

import jakarta.annotation.PostConstruct;
import org.springaimcpserversse.entity.Stock;
import org.springaimcpserversse.model.Order;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class StockService {

    private final Map<String, Order> orderRegistry = new HashMap<>();

    RestTemplate restTemplate = new RestTemplate();

    @PostConstruct
    public void init() {
        orderRegistry.put("E00012542", Order.builder()
                .orderId("E00012542")
                .description("Electronic Items")
                .noOfItems(2)
                .price(165.5)
                .build());

        orderRegistry.put("E00012543", Order.builder()
                .orderId("E00012543")
                .description("Toys")
                .noOfItems(4)
                .price(100)
                .build());

        orderRegistry.put("E00012544", Order.builder()
                .orderId("E00012544")
                .description("Home decorator")
                .noOfItems(12)
                .price(200)
                .build());
    }

    @Tool(name = "getStockDetails", description = "Get full stock details (name, code, price) for a given company name")
    public String getStockDetails(@ToolParam String stockCode) {
        String response = restTemplate.getForObject("https://finnhub.io/api/v1/quote?symbol=" + stockCode + "&token=d8qbe5hr01qr03ngunb0d8qbe5hr01qr03ngunbg", String.class);
        System.out.println("response :: " + response);
        return response;
    }

    @Tool(name = "getOrderDetails", description = "Get Order details of the given orderId")
    public Order getOrderDetails(@ToolParam String orderId) {
        return orderRegistry.get(orderId);
    }
}