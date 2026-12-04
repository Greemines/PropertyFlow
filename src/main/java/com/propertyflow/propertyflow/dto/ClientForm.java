package com.propertyflow.propertyflow.dto;

import com.propertyflow.propertyflow.model.AreaUnit;
import com.propertyflow.propertyflow.model.Client;
import com.propertyflow.propertyflow.model.PropertyType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class ClientForm {

    @NotBlank(message = "Name is required")
    @Size(max = 120, message = "Name is too long")
    private String fullName;

    @NotBlank(message = "Phone is required")
    @Size(max = 30, message = "Phone is too long")
    private String phone;

    @Email(message = "Enter a valid email")
    private String email;

    @NotNull(message = "Budget is required")
    @Positive(message = "Budget must be greater than zero")
    private Long budget;

    private PropertyType preferredType;

    private String preferredCity;

    private Double minArea;

    private AreaUnit areaUnit = AreaUnit.MARLA;

    private Double preferredLatitude;

    private Double preferredLongitude;

    @Positive(message = "Radius must be greater than zero")
    private Double radiusKm;

    @Size(max = 1000, message = "Notes are too long")
    private String notes;

    public static ClientForm from(Client client) {
        ClientForm form = new ClientForm();
        form.setFullName(client.getFullName());
        form.setPhone(client.getPhone());
        form.setEmail(client.getEmail());
        form.setBudget(client.getBudget());
        form.setPreferredType(client.getPreferredType());
        form.setPreferredCity(client.getPreferredCity());
        form.setMinArea(client.getMinAreaSqft());
        form.setAreaUnit(AreaUnit.SQFT);
        form.setPreferredLatitude(client.getPreferredLatitude());
        form.setPreferredLongitude(client.getPreferredLongitude());
        form.setRadiusKm(client.getRadiusKm());
        form.setNotes(client.getNotes());
        return form;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getBudget() {
        return budget;
    }

    public void setBudget(Long budget) {
        this.budget = budget;
    }

    public PropertyType getPreferredType() {
        return preferredType;
    }

    public void setPreferredType(PropertyType preferredType) {
        this.preferredType = preferredType;
    }

    public String getPreferredCity() {
        return preferredCity;
    }

    public void setPreferredCity(String preferredCity) {
        this.preferredCity = preferredCity;
    }

    public Double getMinArea() {
        return minArea;
    }

    public void setMinArea(Double minArea) {
        this.minArea = minArea;
    }

    public AreaUnit getAreaUnit() {
        return areaUnit;
    }

    public void setAreaUnit(AreaUnit areaUnit) {
        this.areaUnit = areaUnit;
    }

    public Double getPreferredLatitude() {
        return preferredLatitude;
    }

    public void setPreferredLatitude(Double preferredLatitude) {
        this.preferredLatitude = preferredLatitude;
    }

    public Double getPreferredLongitude() {
        return preferredLongitude;
    }

    public void setPreferredLongitude(Double preferredLongitude) {
        this.preferredLongitude = preferredLongitude;
    }

    public Double getRadiusKm() {
        return radiusKm;
    }

    public void setRadiusKm(Double radiusKm) {
        this.radiusKm = radiusKm;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}