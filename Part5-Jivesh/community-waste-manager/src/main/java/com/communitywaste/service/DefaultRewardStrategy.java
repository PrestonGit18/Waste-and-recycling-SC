package com.communitywaste.service;

import com.communitywaste.model.MaterialType;

public final class DefaultRewardStrategy implements RewardStrategy {
    @Override
    public int calculatePoints(MaterialType materialType) {
        return switch (materialType) {
            case PAPER -> 10;
            case PLASTIC -> 15;
            case GLASS -> 20;
            case METAL -> 25;
            case BULKY_WASTE -> 5;
        };
    }
}
