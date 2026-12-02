package com.propertyflow.propertyflow.dto;

import com.propertyflow.propertyflow.model.AreaUnit;
import com.propertyflow.propertyflow.model.PropertyType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PropertyForm {

    private String category;
    private PropertyType type;
    private String title;
    private String description;
    private String city;
    private String sector;
    private String address;
    private Long price;
    private Double areaValue;
    private AreaUnit areaUnit = AreaUnit.MARLA;
    private Double latitude;
    private Double longitude;
    private Integer bedrooms;
    private Integer bathrooms;
    private Integer floors;
    private String plotNumber;
}