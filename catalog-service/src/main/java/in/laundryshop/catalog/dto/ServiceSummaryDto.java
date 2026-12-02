package in.laundryshop.catalog.dto;

import in.laundryshop.common.enums.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceSummaryDto {
    private UUID id;
    private UUID categoryId;
    private String categoryName;
    private String name;
    private ServiceType serviceType;
    private String pieceType;
    private String description;
    private BigDecimal currentPrice;
    private boolean active;
}
