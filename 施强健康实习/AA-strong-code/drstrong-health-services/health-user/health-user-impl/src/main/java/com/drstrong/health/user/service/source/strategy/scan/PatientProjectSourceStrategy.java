package com.drstrong.health.user.service.source.strategy.scan;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.user.dto.request.activity.ActivityFindRequest;
import com.drstrong.health.user.dto.request.activity.ActivityManageInfoRequest;
import com.drstrong.health.user.dto.request.source.SourceCommonRequest;
import com.drstrong.health.user.dto.request.source.payload.ProjectPayloadRequest;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.entity.SourceConfigEntity;
import com.drstrong.health.user.service.activity.IActivityProjectManageService;
import com.drstrong.health.user.service.source.ISourceConfigService;
import com.drstrong.health.user.service.source.IUserInformationCommonService;
import com.drstrong.health.user.service.source.strategy.SourceStrategy;
import com.drstrong.health.user.vo.activity.ActivityInfoVO;
import com.drstrong.health.user.vo.source.ProjectPayloadResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * @Author andy
 * @CDate 2025/3/14
 */
@Slf4j
@Component("PatientProjectSourceStrategy")
public class PatientProjectSourceStrategy implements SourceStrategy {

    @Resource
    private IUserInformationCommonService userInformationService;

    @Override
    public Object execute(SourceCommonRequest sourceCommonRequest) {
        validateParams(sourceCommonRequest.getPayload());

        ActivityInfoVO activityInfoVO = userInformationService.getActivityProjectInfo(sourceCommonRequest);

        if (activityInfoVO != null) {
            return new ProjectPayloadResponse(activityInfoVO.getProjectImgUrl());
        }
        log.info("没有获取活动项目信息，展示默认页 sourceCommonRequest:{}", sourceCommonRequest);
        return userInformationService.defaultInfo(sourceCommonRequest);
    }
}