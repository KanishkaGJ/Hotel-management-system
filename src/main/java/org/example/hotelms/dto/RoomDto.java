package org.example.hotelms.dto;

import jakarta.validation.constraints.*;

public class RoomDto {
    @NotBlank(message = "Room id is required")
    private String id;

    @NotBlank(message = "Type is required")
    private String typeId;

    @NotNull @Min(0)
    private Integer capacity;

    @NotNull @DecimalMin(value = "0.0", inclusive = true)
    private Double baseRate;

    private Boolean active = true;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTypeId() { return typeId; }
    public void setTypeId(String typeId) { this.typeId = typeId; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public Double getBaseRate() { return baseRate; }
    public void setBaseRate(Double baseRate) { this.baseRate = baseRate; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
