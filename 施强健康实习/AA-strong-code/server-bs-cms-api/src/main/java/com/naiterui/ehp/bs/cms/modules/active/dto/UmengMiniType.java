package com.naiterui.ehp.bs.cms.modules.active.dto;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.ocean.rawsdk.client.exception.OceanException;
import com.drstrong.health.common.ensure.Ensure;
import com.naiterui.ehp.bs.cms.modules.active.enums.ActiveTypeEnum;
import com.naiterui.ehp.bs.cms.modules.active.enums.PeriodTypeEnum;
import com.umeng.umini.param.UmengUminiAppIndicatorDTO;
import com.umeng.umini.param.UmengUminiGetOverviewParam;
import com.umeng.umini.param.UmengUminiGetOverviewResult;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.naiterui.ehp.bs.cms.modules.active.job.ActiveJob.YYYY_MM_DD;

/**
 * @author zws
 * 友盟微信小程序类型（仅有患者）
 */
public class UmengMiniType extends UmengType {

    private final UmengUminiGetOverviewParam mini;

    private static final String ACTIVE_USER = "activeUser";
    private static final Integer PAGE_INDEX = 1;
    private static final Integer PAGE_SIZE = 50;

    public UmengMiniType(Integer platformType, String appKeyParam) {
        super(platformType);
        mini = new UmengUminiGetOverviewParam();
        mini.setDataSourceId(appKeyParam);
        mini.setIndicators(ACTIVE_USER);
        mini.setPageIndex(PAGE_INDEX);
        mini.setPageSize(PAGE_SIZE);
    }

    @Override
    public void setParam(boolean isExistDateParam, PlatformDTO platformDTO) {
        DateTime begin;
        DateTime end;
        Integer activeType = platformDTO.getActiveType();
        String statDate = platformDTO.getStatDate();
        if (ActiveTypeEnum.DAY_ACTIVE.getCode().equals(activeType)) {
            begin = isExistDateParam ? DateUtil.parse(statDate, YYYY_MM_DD) : DateUtil.parse(DateUtil.format(DateUtil.yesterday(), YYYY_MM_DD));
            String beginTime = DateUtil.format(begin, YYYY_MM_DD);
            end = begin;
            mini.setTimeUnit(PeriodTypeEnum.MINI_TIME_DAY.getPeriodType());
            mini.setFromDate(beginTime);
            mini.setToDate(beginTime);
        } else {
            begin = isExistDateParam ? DateUtil.beginOfMonth(DateUtil.parse(statDate, YYYY_MM_DD)) : DateUtil.beginOfMonth(DateUtil.lastMonth());
            String monthStart = DateUtil.format(begin, YYYY_MM_DD);
            end = DateUtil.endOfMonth(begin);
            String monthEnd = DateUtil.format(end, YYYY_MM_DD);
            mini.setTimeUnit(PeriodTypeEnum.MINI_TIME_MONTH.getPeriodType());
            mini.setFromDate(monthStart);
            mini.setToDate(monthEnd);
        }
        Ensure.that(begin.compareTo(new Date()) < 0).isTrue().orThrowBusinessException("起始时间错误");
        Ensure.that(end.compareTo(new Date()) < 0).isTrue().orThrowBusinessException("错误时间错误");
    }

    @Override
    public ActiveUserDTO execute() throws OceanException {
        UmengUminiGetOverviewResult result = super.getApiExecutor().execute(mini);
        ActiveUserDTO activeUserDTO = new ActiveUserDTO();
        List<ActiveUserInfoDTO> activeUserInfoDTOList = new ArrayList<>();
        if (result != null && result.getSuccess() && result.getData().getData().length > 0) {
            UmengUminiAppIndicatorDTO[] dataArray = result.getData().getData();
            for (UmengUminiAppIndicatorDTO miniIndicatorDTO : dataArray) {
                ActiveUserInfoDTO activeUserInfoDTO = new ActiveUserInfoDTO();
                activeUserInfoDTO.setDate(mini.getFromDate());
                activeUserInfoDTO.setValue(miniIndicatorDTO.getActiveUser().intValue());
                activeUserInfoDTOList.add(activeUserInfoDTO);
            }
        }else{
            throw new RuntimeException("友盟返回空或调用失败");
        }
        activeUserDTO.setActiveUserInfo(activeUserInfoDTOList);
        return activeUserDTO;
    }
}
