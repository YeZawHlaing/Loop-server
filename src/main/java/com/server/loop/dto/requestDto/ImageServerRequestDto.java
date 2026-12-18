package com.server.loop.dto.requestDto;


import java.util.List;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImageServerRequestDto {

    @Size(max = 100)
    private String folder; // e.g., "products", "posts", "pages"

    @Size(max = 100)
    private String storageBucket;

    private Long uploadedByUserId;

    // Optional: used when replacing/reordering existing R2 URLs without new files
    private List<String> keepImageUrls;
}
