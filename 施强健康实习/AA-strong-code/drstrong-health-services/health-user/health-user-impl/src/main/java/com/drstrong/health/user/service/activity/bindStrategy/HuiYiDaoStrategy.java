package com.drstrong.health.user.service.activity.bindStrategy;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ThirdPartyRegisterMqMsg;
import com.drstrong.health.common.vo.doctor.DoctorDetailsVO;
import com.drstrong.health.finance.model.response.TaxStatusResponse;
import com.drstrong.health.finance.remote.api.TaxStatusRemoteApi;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.model.digitalmarketing.common.request.CommonRegisterRequest;
import com.drstrong.health.third.party.remote.api.digitalmarketing.common.DigitalMarketingRemoteApi;
import com.drstrong.health.user.config.properties.MqProperties;
import com.drstrong.health.user.dto.DoctorOperationResultDTO;
import com.drstrong.health.user.dto.request.activity.ActivityManageUpdateRequest;
import com.drstrong.health.user.dto.response.activity.ActivityCMSDoctorResponse;
import com.drstrong.health.user.entity.ActivityProjectPatientEntity;
import com.drstrong.health.user.entity.ThirdPartyUserStatus;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.handler.CommonThirdDealHandler;
import com.drstrong.health.user.handler.MqMessageHandler;
import com.drstrong.health.user.remote.CMSRemotePlus;
import com.drstrong.health.user.remote.TaxStatusRemotePlus;
import com.drstrong.health.user.service.activity.IActivityProjectPatientService;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.ucenter.IThirdPartyUserStatusService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.redisson.api.RList;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class HuiYiDaoStrategy extends AbstractBindStrategy {


    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private MqProperties mqProperties;

    @Resource
    private CommonThirdDealHandler commonThirdDealHandler;





    @Override
    public ActivityEnum getActivityEnum() {
        return ActivityEnum.DM_HUIYIDAO;
    }


    @Override
    public DoctorOperationResultDTO cmsBindDoctor(ActivityManageUpdateRequest activityManageUpdateRequest) {
        log.info("慧医道CMS绑定医生 cmsBindDoctor:{}", JSONObject.toJSONString(activityManageUpdateRequest));
        DoctorOperationResultDTO dto = super.cmsBindDoctor(activityManageUpdateRequest);
        List<Long> addedDoctorIds = dto.getAddedDoctorIds();
        if (addedDoctorIds.isEmpty()) {
            log.info("慧医道CMS绑定医生 addedDoctorIds的医生为空");
            return dto;
        }

        //待办开关默认开启
        commonThirdDealHandler.openBacklog(activityManageUpdateRequest, addedDoctorIds);

        //初始化三方注册记录信息
        commonThirdDealHandler.initThirdRegister(addedDoctorIds, ThirdPartyEnum.HUI_YI_DAO.getValue());

        //判定流程
        List<DoctorDetailsVO> doctorDetailsVOS = commonThirdDealHandler.doHandlerDealThirdRegister(addedDoctorIds, ThirdPartyEnum.HUI_YI_DAO.getValue());

        doctorDetailsVOS.forEach(doctorDetailsVO -> {
            ThirdPartyRegisterMqMsg msg = ThirdPartyRegisterMqMsg.builder()
                    .doctorDetailsVOS(doctorDetailsVO)
                    .thirdPartyType(ThirdPartyEnum.HUI_YI_DAO.getValue())
                    .businessNode(1).build();
            mqMessageHandler.sendMsg(mqProperties.getDoctorRegisterTopic(), null, msg);
            log.info("慧医道发送CMS绑定医生消息成功 ucUserId:{}", doctorDetailsVO.getUcUserId());
        });
        return dto;

    }
}
