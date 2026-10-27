package ormapping.model;

import java.math.BigDecimal;

/** Projection row of the stock value query (constructor expression in JPQL). */
public record StockRow(String name, BigDecimal totalValue) {
}
