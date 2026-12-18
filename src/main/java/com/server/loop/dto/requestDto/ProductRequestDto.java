package com.server.loop.dto.requestDto;

import java.util.Set;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequestDto {

    @NotBlank(message = "Product name is required")
    @Size(max = 150)
    private String productName;

    private String description;

    @Min(value = 0, message = "Quantity cannot be negative")
    private int quantity;

    @Min(value = 0, message = "Price cannot be negative")
    private int price;

    @NotNull(message = "Page ID is required")
    private Long pageId;

    private Long imageServerId;

    private Set<Long> hashtagIds;
}
