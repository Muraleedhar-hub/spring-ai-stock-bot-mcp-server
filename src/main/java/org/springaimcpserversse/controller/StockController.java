package org.springaimcpserversse.controller;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springaimcpserversse.entity.Stock;
import org.springaimcpserversse.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class StockController {

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    public StockService stockService;

    @RequestMapping("/getStockDetails")
    public String getSockDetails(@RequestParam String stockCode) {
        return stockService.getStockDetails(stockCode);
    }
}
