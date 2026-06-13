package com.drstrong.health.third.party.digitalmarketing.healthway.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.third.party.digitalmarketing.feign.plus.UserFeignPlus;
import com.drstrong.health.third.party.digitalmarketing.healthway.properties.HealthWayProperties;
import com.drstrong.health.third.party.digitalmarketing.healthway.service.IHealthWayService;
import com.drstrong.health.third.party.digitalmarketing.healthway.utils.HealthWayRequestUtils;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.enums.ThirdPartyRegisterExamineEnum;
import com.drstrong.health.third.party.model.digitalmarketing.common.request.CommonRegisterRequest;
import com.drstrong.health.third.party.model.digitalmarketing.common.response.DigitalMarketResult;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.ReviewUserStatusRequest;
import com.drstrong.health.third.party.model.digitalmarketing.healthway.response.HealthWayModel;
import com.drstrong.health.third.party.sign.entity.mysql.ThirdPartyApiInformationEntity;
import com.drstrong.health.third.party.sign.service.ThirdPartyApiInformationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class HealthWayServiceImpl implements IHealthWayService {

    @Resource
    private HealthWayRequestUtils healthWayRequestUtils;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private HealthWayProperties healthWayProperties;

    @Resource
    private ThirdPartyApiInformationService thirdPartyApiInformationService;

    @Override
    public DigitalMarketResult<HealthWayModel> register(CommonRegisterRequest commonRegisterRequest) {
        DigitalMarketResult<HealthWayModel> result = healthWayRequestUtils.execute(commonRegisterRequest, HealthWayModel.class);
        //获取三方apiKey
        ThirdPartyApiInformationEntity entity = thirdPartyApiInformationService.getByThirdPartyFlag(ThirdPartyEnum.HEALTH_WAY.getValue());
        String thirdPartyApiKey = entity.getThirdPartyApiKey();
        //处理注册状态
        List<ReviewUserStatusRequest> reviewUserStatusRequestList = new ArrayList<>();
        ReviewUserStatusRequest reviewUserStatusRequest = new ReviewUserStatusRequest();
        Integer ownerStatus = 10000 == result.getCode() ? ThirdPartyRegisterExamineEnum.REGISTER_SUBMIT_IN_EXAMINE.getValue() : ThirdPartyRegisterExamineEnum.REGISTER_FAIL.getValue();
        reviewUserStatusRequest.setOwnerStatus(ownerStatus);
        reviewUserStatusRequest.setOwnerPhone(commonRegisterRequest.getTelephone());
        reviewUserStatusRequest.setOwnerRemarks(result.getMessage());
        reviewUserStatusRequestList.add(reviewUserStatusRequest);
        userFeignPlus.reviewUserStatus(thirdPartyApiKey, reviewUserStatusRequestList);
        return result;
    }

}
