package com.naiterui.ehp.bs.patient.validation;

import java.util.Date;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.prodocl.Activity;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;

public class ActivityValidation {
    private static Logger logger = LoggerFactory.getLogger(ActivityValidation.class);

    /**
     * ActivityValidation.statusValidate()
     * @Author Amber
     * @Date 2016年3月10日
     * @since 1.0.0
     * @param activity
     * @throws PatientBusinessException
     */
    public static void statusValidate(Activity activity) throws PatientBusinessException {
        if (activity == null) {
            // 活动信息不存在
            logger.error("************** activity validate error: not exist");
            throw new PatientBusinessException(ExceptionCodes.ACTIVITY_NOT_EXIST);
        }
        Date now = new Date();
        if (activity.getStart().after(now)) {
            // 活动未开始
            logger.error("************** activity validate error: not start");
            throw new PatientBusinessException(ExceptionCodes.ACTIVITY_NOT_START);
        }

        if (activity.getEnd().before(now)) {
            // 活动已结束
            logger.error("************** activity validate error: is end");
            throw new PatientBusinessException(ExceptionCodes.ACTIVITY_IS_END);
        }
    }
}
