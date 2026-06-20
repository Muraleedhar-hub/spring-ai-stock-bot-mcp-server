package org.springaimcpserversse.service;

import org.springaimcpserversse.model.Stock;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StockQuoteParser {

    // Matches:  **Label** | value |
    private static final Pattern TABLE_ENTRY =
            Pattern.compile("\\*\\*([^*]+)\\*\\*\\s*\\|\\s*([^|]+)");

    // Extracts symbol from "AAPL is trading..."
    private static final Pattern SYMBOL =
            Pattern.compile("^([A-Z]{1,5})\\s+is trading");

    // Extracts change direction
    private static final Pattern DIRECTION =
            Pattern.compile("trading\\s+\\*\\*(up|down)");

    public static Stock parse(String symbol, String rawResponse) {

        // ── 1. Split on "||" to separate table section from narrative ──────
        String[] parts = rawResponse.split("\\|\\|");

        // ── 2. Build a key→value map from each table segment ─────────────
        Map<String, String> fields = new HashMap<>();
        for (String part : parts) {
            Matcher m = TABLE_ENTRY.matcher(part.trim());
            if (m.find()) {
                String key   = m.group(1).trim();
                String value = m.group(2).trim();
                fields.put(key, value);
            }
        }

        // ── 3. Identify the trailing narrative sentence ───────────────────
        String summary = "";
        String trailing = parts[parts.length - 1];
        int lastPipe = trailing.lastIndexOf('|');
        if (lastPipe >= 0 && lastPipe < trailing.length() - 1) {
            summary = trailing.substring(lastPipe + 1).trim();
        }

        // ── 4. Parse direction from narrative ────────────────────────────
        boolean trending = true;
        Matcher dirMatcher = DIRECTION.matcher(rawResponse);
        if (dirMatcher.find()) {
            trending = "up".equalsIgnoreCase(dirMatcher.group(1));
        }

        // ── 5. Map fields → POJO ─────────────────────────────────────────
        return Stock.builder()
                .symbol(symbol)
                .currentPrice(parsePrice(fields.get("Current Price")))
                .change(parseChange(fields.get("Change")))
                .changePercent(parsePercent(fields.get("Change")))
                .open(parsePrice(fields.get("Open")))
                .high(parsePrice(fields.get("High")))
                .low(parsePrice(fields.get("Low")))
                .previousClose(parsePrice(fields.get("Previous Close")))
                .summary(summary)
                .trending(trending)
                .build();
    }

    // ── Helper methods ────────────────────────────────────────────────────

    /** Strips $ and commas, parses double.  e.g. "$298.01" → 298.01 */
    private static double parsePrice(String raw) {
        if (raw == null || raw.isBlank()) return 0.0;
        return Double.parseDouble(raw.replaceAll("[^\\d.]", ""));
    }

    /** Extracts the signed dollar change.  e.g. "+$2.06 (+0.70%)" → 2.06 */
    private static double parseChange(String raw) {
        if (raw == null || raw.isBlank()) return 0.0;
        Pattern p = Pattern.compile("([+-]?)\\$?([\\d.]+)");
        Matcher m = p.matcher(raw);
        if (m.find()) {
            double val = Double.parseDouble(m.group(2));
            return "-".equals(m.group(1)) ? -val : val;
        }
        return 0.0;
    }

    /** Extracts the percentage.  e.g. "+$2.06 (+0.70%)" → 0.70 */
    private static double parsePercent(String raw) {
        if (raw == null || raw.isBlank()) return 0.0;
        Pattern p = Pattern.compile("\\(([+-]?[\\d.]+)%\\)");
        Matcher m = p.matcher(raw);
        if (m.find()) {
            return Double.parseDouble(m.group(1));
        }
        return 0.0;
    }
}
