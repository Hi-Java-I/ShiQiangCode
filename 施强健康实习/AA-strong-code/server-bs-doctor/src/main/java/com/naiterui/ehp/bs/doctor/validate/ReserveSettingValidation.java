package com.naiterui.ehp.bs.doctor.validate;

import java.util.List;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.prodocl.DrReserveSetting;
import com.naiterui.ehp.bs.doctor.vo.video.CustomSettingParam;

/**
 * 出诊设置信息校验
 *
 * @author Amber
 * @since 1.0.0
 */
public class ReserveSettingValidation {
    /**
     * 周循环校验
     * ReserveSettingValidation.validateWeeklyCycle()
     *
     * @param weeklyCycle
     *
     * @throws BusinessException
     * @Author Amber
     * @Date 2016年8月16日
     * @since 1.0.0
     */
    private static String validateWeeklyCycle(List<String> weeklyCycle) throws BusinessException {
        String validateResult = null;
        for (String weekSetting : weeklyCycle) {
            String[] weekStr = weekSetting.split(" ");
            if (weekStr.length != 4) {
                // 出诊时间格式有误，周循环数据不符合规则
                throw new BusinessException(ExceptionCodes.RESERVE_SETTING_ILLEGAL);
            }
            Integer week = Integer.valueOf(weekStr[0]);
            Integer hour = Integer.valueOf(weekStr[1]);
            Integer min = Integer.valueOf(weekStr[2]);
            if (week < 1 || week > 7 || hour < DrReserveSetting.BEGIN_HOUR || hour > DrReserveSetting.END_HOUR
                    || (min != 0 && min != DrReserveSetting.TIME_LONG)) {
                // 出诊时间格式有误，周循环数据不符合规则
                throw new BusinessException(ExceptionCodes.RESERVE_SETTING_ILLEGAL);
            }

        }
        return validateResult;
    }

    /**
     * 出诊时间设置参数校验
     * ReserveSettingValidation.validateSetting()
     *
     * @param weeklyAdd
     * @param weeklyCancel
     * @param customParamList
     *
     * @throws BusinessException
     * @Author Amber
     * @Date 2016年8月16日
     * @since 1.0.0
     */
    public static void validateSetting(List<String> weeklyAdd, List<String> weeklyCancel, List<CustomSettingParam> customParamList) throws BusinessException {
        // 新增周循环校验
        if (weeklyAdd != null) {
            validateWeeklyCycle(weeklyAdd);
        }
        // 取消周循环校验
        if (weeklyCancel != null) {
            validateWeeklyCycle(weeklyCancel);
        }
        // 自定义注册
        if (customParamList != null) {
            for (CustomSettingParam param : customParamList) {
                if (!param.validate()) {
                    throw new BusinessException(ExceptionCodes.RESERVE_SETTING_ILLEGAL);
                }
            }
        }

    }
}
