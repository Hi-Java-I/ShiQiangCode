package com.naiterui.ehp.bs.cms.modules.active.job;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.ocean.rawsdk.client.exception.OceanException;
import com.drstrong.health.common.ensure.Ensure;
import com.naiterui.ehp.bs.cms.modules.active.dto.ActiveUserDTO;
import com.naiterui.ehp.bs.cms.modules.active.dto.ActiveUserInfoDTO;
import com.naiterui.ehp.bs.cms.modules.active.dto.PlatformDTO;
import com.naiterui.ehp.bs.cms.modules.active.dto.UmengTypeFactory;
import com.naiterui.ehp.bs.cms.modules.active.entity.UserActive;
import com.naiterui.ehp.bs.cms.modules.active.enums.ActiveTypeEnum;
import com.naiterui.ehp.bs.cms.modules.active.service.UserActiveService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author zws
 */
@Slf4j
public class ActiveJob {
    public static final String YYYY_MM_DD = "yyyy-MM-dd";

    @Resource
    private UserActiveService activeService;

    /**
     * 用户活跃定时器
     */
    @XxlJob(value = "statisticalActivity")
    public ReturnT<String> statisticalActivity() {
        String param = XxlJobHelper.getJobParam();
        XxlJobHelper.log("传入参数param: " + param);
        PlatformDTO platformDTO = JSON.parseObject(param, PlatformDTO.class);
        convert(platformDTO).forEach(this::statisticalActivity);
        return ReturnT.SUCCESS;
    }

    public List<PlatformDTO> convert(PlatformDTO platformDTO) {
        List<PlatformDTO> result = new ArrayList<>();
        if (CharSequenceUtil.isNotEmpty(platformDTO.getStartDate()) && CharSequenceUtil.isNotEmpty(platformDTO.getEndDate())) {
            List<DateTime> dateTimes = ActiveTypeEnum.isDayActive(platformDTO.getActiveType())? DateUtil.rangeToList(DateUtil.parse(platformDTO.getStartDate(), YYYY_MM_DD), DateUtil.parse(platformDTO.getEndDate(), YYYY_MM_DD), DateField.DAY_OF_YEAR)
                    :DateUtil.rangeToList(DateUtil.parse(platformDTO.getStartDate(), YYYY_MM_DD), DateUtil.parse(platformDTO.getEndDate(), YYYY_MM_DD), DateField.MONTH);
            dateTimes.forEach(x -> result.add(platformDTO.copy(DateUtil.format(x, YYYY_MM_DD))));
        } else {
            result.add(platformDTO);
        }
        return result;
    }

    /**
     * 统计用户活跃
     */
    private void statisticalActivity(PlatformDTO platformDTO) {
        if (platformDTO != null && CollUtil.isNotEmpty(platformDTO.getAppKeyParam())) {
            List<String> appKeyParamList = platformDTO.getAppKeyParam();
            UserActive resultActive = new UserActive();
            resultActive.initField();
            Ensure.that(platformDTO.getActiveType()).isNotNull().orThrowBusinessException("参数ActiveType为空");
            Integer activeType = platformDTO.getActiveType();
            resultActive.setPlatformType(platformDTO.getPlatformType())
                    .setActiveType(activeType);
            //是否存在参数日期
            boolean isExistDateParam = CharSequenceUtil.isNotEmpty(platformDTO.getStatDate());
            if (isExistDateParam) {
                resultActive.setStatDate(DateUtil.parse(platformDTO.getStatDate(), YYYY_MM_DD));
            } else {
                if (ActiveTypeEnum.DAY_ACTIVE.getCode().equals(activeType)) {
                    resultActive.setStatDate(DateUtil.parse(DateUtil.yesterday().toString(), YYYY_MM_DD));
                } else {
                    resultActive.setStatDate(DateUtil.parse(DateUtil.beginOfMonth(DateUtil.lastMonth()).toString(), YYYY_MM_DD));
                }
            }
            activeService.getUserActiveByActive(resultActive);
            resultActive.initFieldWithoutStatDate();
            for (String appKeyParam : appKeyParamList) {
                XxlJobHelper.log("appKey: " + appKeyParam);
                UserActive active = null;
                active = umengGetData(appKeyParam, isExistDateParam, platformDTO);
                addActive(resultActive, active);
            }
            activeService.saveOrUpdate(resultActive);
        }
    }

    /**
     * 用户活跃相加
     */
    public void addActive(UserActive resultActive, UserActive active) {
        XxlJobHelper.log("友盟请求结果: " + active);
        if (active != null) {
            resultActive.setActivityUsers(active.getActivityUsers() + resultActive.getActivityUsers())
                    .setStatDate(active.getStatDate());
        }
    }

    /**
     * 友盟统计月活/范围
     */
    public UserActive umengGetData(String appKeyParam, boolean isExistDateParam, PlatformDTO platformDTO) {
        try {
            ActiveUserDTO activeUserDTO = null;
            UserActive active = new UserActive();
            active.initField();
            Integer platformType = platformDTO.getPlatformType();
            UmengTypeFactory umengTypeFactory = new UmengTypeFactory(platformType, appKeyParam);
            umengTypeFactory.setParam(isExistDateParam, platformDTO);
            activeUserDTO = umengTypeFactory.execute();

            if (activeUserDTO.getActiveUserInfo() != null) {
                List<ActiveUserInfoDTO> activeUserInfoDTOList = activeUserDTO.getActiveUserInfo();
                for (ActiveUserInfoDTO activeUserInfoDTO : activeUserInfoDTOList) {
                    active.setActivityUsers(active.getActivityUsers() + activeUserInfoDTO.getValue());
                    active.setStatDate(DateUtil.parse(activeUserInfoDTO.getDate(),YYYY_MM_DD));
                }
            }
            XxlJobHelper.log("用户活跃：" + active.getActivityUsers());
            return active;
        } catch (OceanException e) {
            String oceanException = "errorCode=" + e.getErrorCode() + ", errorMessage=" + e.getErrorMessage();
            XxlJobHelper.log(oceanException);
            log.info(oceanException);
        }
        return null;
    }
}
