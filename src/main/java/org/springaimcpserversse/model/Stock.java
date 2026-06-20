package org.springaimcpserversse.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Stock {

    private String symbol;
    private double currentPrice;
    private double change;
    private double changePercent;
    private double open;
    private double high;
    private double low;
    private double previousClose;
    private String summary;        // the narrative sentence after the table
    private boolean trending;      // true = up, false = down
}
