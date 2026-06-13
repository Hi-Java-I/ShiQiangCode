package com.drstrong.health.third.party.digitalmarketing.healthway.service;

import com.drstrong.health.third.party.model.digitalmarketing.common.request.CommonRegisterRequest;
import com.drstrong.health.third.party.model.digitalmarketing.common.response.DigitalMarketResult;
import com.drstrong.health.third.party.model.digitalmarketing.healthway.response.HealthWayModel;

public interface IHealthWayService {
    DigitalMarketResult<HealthWayModel> register(CommonRegisterRequest commonRegisterRequest);
}
