package com.drstrong.health.user.service.activity.bindStrategy;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.ThirdPartyRegisterMqMsg;
import com.drstrong.health.common.vo.doctor.DoctorDetailsVO;
import com.drstrong.health.finance.model.response.TaxStatusResponse;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.user.config.properties.MqProperties;
import com.drstrong.health.user.dto.DoctorOperationResultDTO;
import com.drstrong.health.user.dto.request.activity.ActivityManageUpdateRequest;
import com.drstrong.health.user.entity.ActivityProjectPatientEntity;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.handler.CommonThirdDealHandler;
import com.drstrong.health.user.handler.MqMessageHandler;
import com.drstrong.health.user.remote.TaxStatusRemotePlus;
import com.drstrong.health.user.service.activity.IActivityProjectPatientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
public class HealthWayStrategy extends AbstractBindStrategy {


    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private MqProperties mqProperties;


    @Resource
    private CommonThirdDealHandler commonThirdDealHandler;

    @Resource
    private IActivityProjectPatientService activityProjectPatientService;

    @Override
    public ActivityEnum getActivityEnum() {
        return ActivityEnum.DM_HEALTHWAY;
    }

    @Override
    public DoctorOperationResultDTO cmsBindDoctor(ActivityManageUpdateRequest activityManageUpdateRequest) {
        log.info("健康之路CMS绑定医生 cmsBindDoctor:{}", JSONObject.toJSONString(activityManageUpdateRequest));
        DoctorOperationResultDTO dto = super.cmsBindDoctor(activityManageUpdateRequest);
        List<Long> addedDoctorIds = dto.getAddedDoctorIds();
        if (addedDoctorIds.isEmpty()) {
            log.info("健康之路CMS绑定医生 addedDoctorIds的医生为空");
            return dto;
        }
        //待办开关默认开启
        commonThirdDealHandler.openBacklog(activityManageUpdateRequest, addedDoctorIds);

        //初始化三方注册记录信息
        commonThirdDealHandler.initThirdRegister(addedDoctorIds, ThirdPartyEnum.HEALTH_WAY.getValue());

        //判定流程
        List<DoctorDetailsVO> doctorDetailsVOS = commonThirdDealHandler.doHandlerDealThirdRegister(addedDoctorIds, ThirdPartyEnum.HEALTH_WAY.getValue());

        doctorDetailsVOS.forEach(doctorDetailsVO -> {
            ThirdPartyRegisterMqMsg msg = ThirdPartyRegisterMqMsg.builder()
                    .doctorDetailsVOS(doctorDetailsVO)
                    .thirdPartyType(ThirdPartyEnum.HEALTH_WAY.getValue())
                    .businessNode(1).build();
            mqMessageHandler.sendMsg(mqProperties.getDoctorRegisterTopic(), null, msg);
            log.info("健康之路发送CMS绑定医生消息成功 ucUserId:{}", doctorDetailsVO.getUcUserId());
        });
        return dto;
    }
}
