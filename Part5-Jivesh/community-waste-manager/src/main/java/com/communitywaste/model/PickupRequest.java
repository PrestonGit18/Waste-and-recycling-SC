package com.communitywaste.model;

import java.time.LocalDate;

public final class PickupRequest {
    private final String residentName;
    private final String address;
    private final MaterialType materialType;
    private final LocalDate pickupDate;
    private String status;

    private PickupRequest(Builder builder) {
        this.residentName = builder.residentName;
        this.address = builder.address;
        this.materialType = builder.materialType;
        this.pickupDate = builder.pickupDate;
        this.status = "PENDING";
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getResidentName() { return residentName; }
    public String getAddress() { return address; }
    public MaterialType getMaterialType() { return materialType; }
    public LocalDate getPickupDate() { return pickupDate; }
    public String getStatus() { return status; }
    public void markCompleted() { status = "COMPLETED"; }

    public static final class Builder {
        private String residentName;
        private String address;
        private MaterialType materialType;
        private LocalDate pickupDate;

        public Builder residentName(String value) { residentName = value; return this; }
        public Builder address(String value) { address = value; return this; }
        public Builder materialType(MaterialType value) { materialType = value; return this; }
        public Builder pickupDate(LocalDate value) { pickupDate = value; return this; }

        public PickupRequest build() {
            if (residentName == null || residentName.isBlank()) throw new IllegalArgumentException("Resident name is required.");
            if (address == null || address.isBlank()) throw new IllegalArgumentException("Address is required.");
            if (materialType == null) throw new IllegalArgumentException("Waste type is required.");
            if (pickupDate == null) throw new IllegalArgumentException("Pickup date is required.");
            return new PickupRequest(this);
        }
    }
}
