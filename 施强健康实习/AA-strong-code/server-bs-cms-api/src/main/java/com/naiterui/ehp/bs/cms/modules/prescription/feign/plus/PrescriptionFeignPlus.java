package com.naiterui.ehp.bs.cms.modules.prescription.feign.plus;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.prescription.PrescriptionUnionUseDrugVO;
import com.drstrong.health.common.vo.prescription.UnionUseDrugVO;
import com.naiterui.ehp.bs.cms.modules.prescription.feign.IPrescriptionFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2024/12/21 14:03
 * @ClassName: PrescriptionFeignPlus
 * @Description : recommend plus 封装类
 */
@Component
@Slf4j
public class PrescriptionFeignPlus {

    @Resource
    private IPrescriptionFeignClient prescriptionFeignClient;

    /**
     * 协定方联合用药列表
     *
     * @param prescriptionSn
     * @return
     */
    public PrescriptionUnionUseDrugVO unionUseDrugList(String prescriptionSn) {
        try {
            log.info("查找协定方联合用药列表入参, prescriptionSn: {}", prescriptionSn);
            Result<PrescriptionUnionUseDrugVO> result = prescriptionFeignClient.unionUseDrugList(prescriptionSn);
            if (result != null && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("查找协定方联合用药列表 error prescriptionSn:{}, result:{}", prescriptionSn, JSONObject.toJSONString(result));
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("查找协定方联合用药列表error, prescriptionSn:{}", prescriptionSn);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Map<String, List<UnionUseDrugVO>> unionUseDrugMap(List<String> prescriptionSns) {
        try {
            log.info("查找协定方联合用药Map入参, prescriptionSns: {}", prescriptionSns);
            Result<Map<String, List<UnionUseDrugVO>>> result = prescriptionFeignClient.unionUseDrugMap(prescriptionSns);
            if (result != null && result.isSuccess()) {
                log.info("查找协定方联合用药Map返回结果, result: {}", JSONObject.toJSONString(result));
                return result.getData();
            } else {
                log.error("查找协定方联合用药Map error prescriptionSns:{}, result:{}", prescriptionSns, JSONObject.toJSONString(result));
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("查找协定方联合用药Map error, prescriptionSns:{}", prescriptionSns);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Boolean checkAutomaticGenerateCombination(String prescriptionSn, Long operatorUcId, String operatorName) {
        Boolean flag = Boolean.TRUE;
        try {
            log.info("校验是否自动生成推荐方入参, prescriptionSn: {}", prescriptionSn);
            Result<Boolean> result = prescriptionFeignClient.checkAutomaticGenerateCombination(prescriptionSn, operatorUcId, operatorName);
            if (result != null && result.isSuccess()) {
                flag = result.getData();
            } else {
                log.error("校验是否自动生成推荐方 error prescriptionSn:{}, result:{}", prescriptionSn, JSONObject.toJSONString(result));
            }
        } catch (Exception e) {
            log.error("校验是否自动生成推荐方 error, prescriptionSn:{}", prescriptionSn);
        }
        return flag;
    }
}
