package com.naiterui.ehp.bs.doctor.utils;

import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.enums.DateTypeEnum;
import com.naiterui.ehp.bs.doctor.dto.DateDTO;

/**
 * 时间维度工具类
 *
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/15
 */
public class TimeDimensionUtil {

    /**
     * 根据类型 获取开始和结束时间
     */
    public static DateDTO getStartAndEndByType(Integer dateType) {
        // todo 顾 放入common
        // todo 顾 方法放入枚举
        DateDTO dateDTO = new DateDTO();
        DateTypeEnum dateTypeEnum = DateTypeEnum.getByValue(dateType);
        switch (dateTypeEnum) {
            case TODAY:
                dateDTO.setStartTime(DateUtil.beginOfDay(DateUtil.date()));
                dateDTO.setEndTime(DateUtil.endOfDay(DateUtil.date()));
                break;
            case YESTERDAY:
                dateDTO.setStartTime(DateUtil.beginOfDay(DateUtil.yesterday()));
                dateDTO.setEndTime(DateUtil.endOfDay(DateUtil.yesterday()));
                break;
            case THIS_WEEK:
                dateDTO.setStartTime(DateUtil.beginOfWeek(DateUtil.date()));
                dateDTO.setEndTime(DateUtil.endOfWeek(DateUtil.date()));
                break;
            case LAST_WEEK:
                dateDTO.setStartTime(DateUtil.beginOfWeek(DateUtil.lastWeek()));
                dateDTO.setEndTime(DateUtil.endOfWeek(DateUtil.lastWeek()));
                break;
            case THIS_MONTH:
                dateDTO.setStartTime(DateUtil.beginOfMonth(DateUtil.date()));
                dateDTO.setEndTime(DateUtil.endOfMonth(DateUtil.date()));
                break;
            case LAST_MONTH:
                dateDTO.setStartTime(DateUtil.beginOfMonth(DateUtil.lastMonth()));
                dateDTO.setEndTime(DateUtil.endOfMonth(DateUtil.lastMonth()));
                break;
            case ALL:
                dateDTO.setStartTime(null);
                dateDTO.setEndTime(null);
                break;
            default:
                break;
        }
        return dateDTO;
    }

    /**
     * 获取环比时间
     */
    public static DateDTO getQOQDateByType(DateDTO date, Integer dateType) {
        DateDTO dateDTO = new DateDTO();
        DateTypeEnum dateTypeEnum = DateTypeEnum.getByValue(dateType);
        switch (dateTypeEnum) {
            case TODAY:
            case YESTERDAY:
                dateDTO.setStartTime(DateUtil.offsetDay(date.getStartTime(), -1));
                dateDTO.setEndTime(DateUtil.offsetDay(date.getEndTime(), -1));
                break;
            case THIS_WEEK:
                dateDTO.setStartTime(DateUtil.offsetWeek(date.getStartTime(), -1));
                dateDTO.setEndTime(DateUtil.offsetWeek(DateUtil.date(), -1));
                break;
            case LAST_WEEK:
                dateDTO.setStartTime(DateUtil.offsetWeek(date.getStartTime(), -1));
                dateDTO.setEndTime(DateUtil.offsetWeek(date.getEndTime(), -1));
                break;
            case THIS_MONTH:
                dateDTO.setStartTime(DateUtil.offsetMonth(date.getStartTime(), -1));
                dateDTO.setEndTime(DateUtil.offsetMonth(DateUtil.date(), -1));
                break;
            case LAST_MONTH:
                dateDTO.setStartTime(DateUtil.offsetMonth(date.getStartTime(), -1));
                dateDTO.setEndTime(DateUtil.offsetMonth(date.getEndTime(), -1));
                break;
            default:
                break;
        }
        return dateDTO;
    }
}
