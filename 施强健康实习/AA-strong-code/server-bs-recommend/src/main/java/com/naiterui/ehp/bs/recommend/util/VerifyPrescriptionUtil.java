package com.naiterui.ehp.bs.recommend.util;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.biz.NameUtils;
import com.naiterui.ehp.bs.recommend.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.vo.LimitConfigVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;
import java.util.List;

/**
 * 校验处方相关参数
 */
@Slf4j
public class VerifyPrescriptionUtil {


    private static Integer limitVersion = 370;



    /**
     * 校验药品价格和小计
     */
    public static void validatePriceAndSummation(List<MedicineDetail> medicineDetails, Summation summation) throws BusinessException {
        BigDecimal grams = BigDecimal.ZERO;
        BigDecimal prices = BigDecimal.ZERO;
        if (CollUtil.isEmpty(medicineDetails)) {
            return;
        }
        for (MedicineDetail medicineDetail : medicineDetails) {
            BigDecimal multiply = medicineDetail.getDecoctionGram().multiply(medicineDetail.getGramPrice()).setScale(2, BigDecimal.ROUND_HALF_UP);
            multiply = PrescriptionCalUtil.handleOneFenPrice(multiply);
            if (!multiply.equals(medicineDetail.getPrice())) {
                throw new BusinessException(BusinessExceptionEnum.MEDICINE_PRICE_NOT_CORRECT.getCode(), BusinessExceptionEnum.MEDICINE_PRICE_NOT_CORRECT.getValue());
            }
            grams = grams.add(medicineDetail.getDecoctionGram());
            prices = prices.add(medicineDetail.getPrice());
        }
    }

    public static void verifyParams(ChineseMedicinePrescriptionAddVO vo) throws BusinessException {
        // 校验患者姓名、年龄
        String patientName = vo.getPatientName();
        if (!LimitValueConfig.validateLimit(LimitValueConfig.PATIENT_NAME, patientName)) {
            log.warn("患者姓名长度不符合规定,patientName : {}", patientName);
            throw new BusinessException(ExceptionCodes.INVALID_CONTENT_LENGTH);
        }
        if (patientName != null) {
            log.debug("患者姓名原始输入: patientName:{}", patientName);
            // 将中文标点符号替换为英文标点符号 from V2.9.2
            patientName = NameUtils.replaceChinesePunctuation(patientName);

            if (!patientName.trim().matches(NameUtils.VALIDATE_REGEX_NAME)) {
                log.warn("患者姓名包含特殊字符: patientName:{}", patientName);
                throw new BusinessException(ExceptionCodes.EMOJI_ERROR);
            }
            vo.setPatientName(patientName);
        }
        Integer patientAge = vo.getPatientAge();
        LimitConfigVO patientAgeConfig = LimitValueConfig.getLimitConfig(LimitValueConfig.PATIENT_AGE);
        // 1-200岁
        if (patientAge == null || patientAge < patientAgeConfig.getMin() || patientAge > patientAgeConfig.getMax()) {
            log.warn("年龄不合理！ age:{}", patientAge);
            throw new BusinessException(ExceptionCodes.REMARK_AGE_INPUT_INVALID);
        }
        // 校验输入的年龄单位，允许的值（空，周，个月，岁）
        String ageUnit = vo.getPatientAgeUnit();
        if (StringUtils.isNotBlank(ageUnit) && RecomPatientBO.AgeUnitEunm.val(ageUnit) == null) {
            log.warn("年龄单位不合法！ patientAgeUnit:{}", ageUnit);
            throw new BusinessException(ExceptionCodes.RECOM_AGE_INPUT_INVALID);
        }
    }

}
