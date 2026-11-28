package com.communitywaste.controller;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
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
        view.setDemoAction(event -> showApiStatusDemonstration());
    }

    private void submitRequest() {
        try {
            MaterialType material = MaterialType.valueOf(view.materialType().toUpperCase());
            LocalDate date = LocalDate.parse(view.pickupDate());
            PickupRequest request = PickupRequest.builder().residentName(view.residentName()).address(view.address()).materialType(material).pickupDate(date).build();
            NominatimService.LookupResult location = nominatimService.lookup(request.getAddress());
            int points = rewardStrategy.calculatePoints(request.getMaterialType());
            view.appendApiHistory(toJson(request, location, points));
            String apiSummary = "\n\nExternal API summary\nAPI: OpenStreetMap Nominatim\nEndpoint: " + NominatimService.ENDPOINT + "\nHTTP status: " + location.statusCode() + "\nJSON response: " + (location.found() ? "Parsed successfully" : "No matching result returned") + "\nUser message: " + location.userMessage();
            if (location.found()) {
                view.updateDashboard(points, "Last request verified: " + location.displayName());
                view.showSuccess("Request summary\nResident: " + request.getResidentName() + "\nAddress: " + request.getAddress() + "\nWaste type: " + request.getMaterialType() + "\nPickup date: " + request.getPickupDate() + "\nVerified location: " + location.displayName() + "\nReward points earned: " + points + apiSummary);
            } else if (location.serviceAvailable()) {
                view.showError("Request summary\nResident: " + request.getResidentName() + "\nAddress: " + request.getAddress() + "\nWaste type: " + request.getMaterialType() + "\nPickup date: " + request.getPickupDate() + apiSummary);
            } else {
                view.updateDashboard(points, "Last request saved; address verification is pending.");
                view.showSuccess("Request summary\nResident: " + request.getResidentName() + "\nAddress: " + request.getAddress() + "\nWaste type: " + request.getMaterialType() + "\nPickup date: " + request.getPickupDate() + "\nReward points earned: " + points + "\nRequest saved successfully." + apiSummary);
            }
        } catch (RuntimeException exception) { view.showError(exception.getMessage() == null ? "Please check the entered information." : exception.getMessage()); }
    }

    private String toJson(PickupRequest request, NominatimService.LookupResult location, int points) {
        JsonObject json = new JsonObject();
        json.addProperty("api", "OpenStreetMap Nominatim"); json.addProperty("endpoint", NominatimService.ENDPOINT); json.addProperty("resident", request.getResidentName()); json.addProperty("address", request.getAddress()); json.addProperty("wasteType", request.getMaterialType().name()); json.addProperty("pickupDate", request.getPickupDate().toString()); json.addProperty("httpStatus", location.statusCode()); json.addProperty("responseCategory", category(location.statusCode())); json.addProperty("serviceAvailable", location.serviceAvailable()); json.addProperty("jsonParsed", location.found()); json.addProperty("displayName", location.displayName()); json.addProperty("rewardPoints", points); json.addProperty("userMessage", location.userMessage());
        return new GsonBuilder().setPrettyPrinting().create().toJson(json);
    }

    private void showApiStatusDemonstration() {
        int[] statuses = {200, 400, 404, 500};
        for (int status : statuses) {
            JsonObject demo = new JsonObject(); demo.addProperty("demo", true); demo.addProperty("api", "OpenStreetMap Nominatim"); demo.addProperty("httpStatus", status); demo.addProperty("responseCategory", category(status)); demo.addProperty("jsonResponse", status == 200 ? "Address JSON parsed successfully" : "Simulated API response");
            demo.addProperty("userMessage", status == 200 ? "Address verified successfully." : status == 400 ? "The address request was invalid. Please enter the address again." : status == 404 ? "Address not found. Please check the address and try again." : "Address verification is temporarily unavailable. Your request was saved and can be verified later.");
            view.appendApiHistory(new GsonBuilder().setPrettyPrinting().create().toJson(demo));
        }
        view.showSuccess("API status demonstration completed.\nOpen API Response History to compare the JSON records for 200, 400, 404, and 500.");
    }

    private String category(int status) { if (status >= 200 && status < 300) return "2xx success"; if (status >= 400 && status < 500) return "4xx client error"; if (status >= 500) return "5xx server error"; return "other"; }
}
