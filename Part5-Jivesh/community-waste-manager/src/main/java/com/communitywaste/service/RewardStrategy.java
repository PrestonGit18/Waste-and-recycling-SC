package com.communitywaste.service;

import com.communitywaste.model.MaterialType;

public interface RewardStrategy {
    int calculatePoints(MaterialType materialType);
}
