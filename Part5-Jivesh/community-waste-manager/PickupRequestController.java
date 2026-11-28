package com.communitywaste.controller;

import com.communitywaste.model.MaterialType;
import com.communitywaste.model.PickupRequest;
import com.communitywaste.service.DefaultRewardStrategy;
import com.communitywaste.service.NominatimService;
import com.communitywaste.view.PickupRequestView;

import java.time.LocalDate;

public final class PickupRequestController {
    private final PickupRequestView view;
    private final NominatimService nominatimService;
    private final DefaultRewardStrategy rewardStrategy;

    public PickupRequestController(PickupRequestView view, NominatimService nominatimService) {
        this.view = view;
        this.nominatimService = nominatimService;
        this.rewardStrategy = new DefaultRewardStrategy();
        view.setSubmitAction(event -> submitRequest());
    }

    private void submitRequest() {
        try {
            MaterialType material = MaterialType.valueOf(view.materialType().toUpperCase());
            LocalDate date = LocalDate.parse(view.pickupDate());
            PickupRequest request = PickupRequest.builder()
                    .residentName(view.residentName())
                    .address(view.address())
                    .materialType(material)
                    .pickupDate(date)
                    .build();

            NominatimService.LookupResult location = nominatimService.lookup(request.getAddress());
            int points = rewardStrategy.calculatePoints(request.getMaterialType());
            if (location.found()) {
                String status = "Last request verified: " + location.displayName();
                view.updateDashboard(points, status);
                view.showSuccess("Request created and address verified.\nVerified location: "
                        + location.displayName() + "\nReward points earned: " + points);
            } else if (location.serviceAvailable()) {
                view.showError("Address not found. Please check the address and try again.");
            } else {
                view.updateDashboard(points, "Last request saved; address verification is pending.");
                view.showSuccess("Request saved successfully.\nAddress verification is temporarily unavailable."
                        + "\nReward points earned: " + points);
            }
        } catch (RuntimeException exception) {
            view.showError(exception.getMessage() == null ? "Please check the entered information." : exception.getMessage());
        }
    }
}
