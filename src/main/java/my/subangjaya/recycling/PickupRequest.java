package my.subangjaya.recycling;

import java.util.Objects;

/** Resident, collection address, material and optional instructions for one pickup. */
record PickupRequest(String resident, String address, Material material, String notes) {
    PickupRequest {
        resident = required(resident, "Resident ID");
        address = required(address, "Collection address");
        Objects.requireNonNull(material, "Choose a material.");
        notes = Objects.requireNonNullElse(notes, "").strip();
    }

    static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return value.strip();
    }

    static Builder builder(String resident, String address, Material material) {
        return new Builder(resident, address, material);
    }

    static final class Builder {
        private final String resident;
        private final String address;
        private final Material material;
        private String notes = "";

        private Builder(String resident, String address, Material material) {
            this.resident = resident;
            this.address = address;
            this.material = material;
        }

        Builder notes(String instructions) {
            notes = instructions;
            return this;
        }

        PickupRequest build() {
            return new PickupRequest(resident, address, material, notes);
        }
    }
}
