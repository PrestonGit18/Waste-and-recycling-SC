package com.communitywaste;

import com.communitywaste.controller.PickupRequestController;
import com.communitywaste.service.NominatimService;
import com.communitywaste.view.PickupRequestView;

import javax.swing.*;

public final class Application {
    private Application() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PickupRequestView view = new PickupRequestView();
            new PickupRequestController(view, new NominatimService());
            view.setVisible(true);
        });
    }
}
