package com.naiterui.ehp.bs.cms.modules.active.dto;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.ocean.rawsdk.client.exception.OceanException;
import com.drstrong.health.common.ensure.Ensure;
import com.naiterui.ehp.bs.cms.modules.active.enums.ActiveTypeEnum;
import com.naiterui.ehp.bs.cms.modules.active.enums.PeriodTypeEnum;
import com.umeng.uapp.param.UmengUappGetActiveUsersParam;
import com.umeng.uapp.param.UmengUappGetActiveUsersResult;

import java.util.Date;

import static com.naiterui.ehp.bs.cms.modules.active.job.ActiveJob.YYYY_MM_DD;

/**
 * @author zws
 * 友盟app类型
 */
public class UmengAppType extends UmengType {

    private final UmengUappGetActiveUsersParam app;

    public UmengAppType(Integer platformType, String appKeyParam) {
        super(platformType);
        app = new UmengUappGetActiveUsersParam();
        app.setAppkey(appKeyParam);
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
            app.setPeriodType(PeriodTypeEnum.APP_TIME_DAY.getPeriodType());
            app.setStartDate(beginTime);
            app.setEndDate(beginTime);
        } else {
            begin = isExistDateParam ? DateUtil.beginOfMonth(DateUtil.parse(statDate, YYYY_MM_DD)) : DateUtil.beginOfMonth(DateUtil.lastMonth());
            String monthStart = DateUtil.format(begin, YYYY_MM_DD);
            end = DateUtil.endOfMonth(begin);
            String monthEnd = DateUtil.format(end, YYYY_MM_DD);
            app.setPeriodType(PeriodTypeEnum.APP_TIME_MONTH.getPeriodType());
            app.setStartDate(monthStart);
            app.setEndDate(monthEnd);
        }
        Ensure.that(begin.compareTo(new Date()) < 0).isTrue().orThrowBusinessException("起始时间错误");
        Ensure.that(end.compareTo(new Date()) < 0).isTrue().orThrowBusinessException("错误时间错误");
    }

    @Override
    public ActiveUserDTO execute() throws OceanException {
        UmengUappGetActiveUsersResult result = super.getApiExecutor().execute(app);
        Ensure.that(result!=null).isTrue().orThrowBusinessException("友盟返回为空");
        return JSON.parseObject(JSON.toJSONString(result), ActiveUserDTO.class);
    }
}
