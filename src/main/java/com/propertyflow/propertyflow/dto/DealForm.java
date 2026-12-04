package com.propertyflow.propertyflow.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealForm {

    private Long propertyId;
    private String buyerName;
    private String buyerPhone;
    private Long salePrice;
}