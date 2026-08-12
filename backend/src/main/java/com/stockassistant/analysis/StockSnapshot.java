package com.stockassistant.analysis;

import jakarta.validation.constraints.*;

public record StockSnapshot(@NotBlank String symbol, @DecimalMin("-1") @DecimalMax("1") double momentum,
                            @DecimalMin("0") @DecimalMax("1") double quality,
                            @DecimalMin("0") @DecimalMax("1") double value,
                            @DecimalMin("0") @DecimalMax("1") double risk) {
}
