package com.naiterui.ehp.bs.recommend.util;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.utils.UserUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @Author Zan
 * @Create 2025/7/1 9:57
 * @ClassName: CombinationUtil
 * @Description : 推荐方相关通用方法
 */
@Component
@Slf4j
public class CombinationUtil {

    /**
     * 推荐方接口——都是医生入参
     * @param prescriptionRecommendedReq
     */
    public void checkCombinationReqToDoctor(PrescriptionRecommendedReq prescriptionRecommendedReq) {
        if (ObjectUtil.isEmpty(prescriptionRecommendedReq)) {
            return;
        }
        Long ucDoctorId = prescriptionRecommendedReq.getUcDoctorId();
        Integer currentRoleId = prescriptionRecommendedReq.getCurrentRoleId();
        if (ObjectUtil.isNull(ucDoctorId) || ObjectUtil.isNull(currentRoleId)) {
            ucDoctorId = UserUtil.getUserId();
            currentRoleId = UserUtil.getRole();
        }
        prescriptionRecommendedReq.setUcDoctorId(ucDoctorId);
        prescriptionRecommendedReq.setCurrentRoleId(currentRoleId);
    }
}
