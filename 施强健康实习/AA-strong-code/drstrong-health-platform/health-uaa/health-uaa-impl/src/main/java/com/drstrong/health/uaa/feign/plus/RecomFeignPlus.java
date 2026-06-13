package com.drstrong.health.uaa.feign.plus;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.AmrRelationPrescriptionVO;
import com.drstrong.health.uaa.feign.RecomFeginClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

@Component
@Slf4j
public class RecomFeignPlus {

    @Resource
    private RecomFeginClient recomFegin;

    public List<AmrRelationPrescriptionVO> getAmrListByPrescriptionSns(List<String> prescriptionSns) {
        log.info("RecomFeignPlus getAmrListByPrescriptionSns start: prescriptionSns={}",  prescriptionSns);
        try {
            Result<List<AmrRelationPrescriptionVO>> result = recomFegin.getAmrListByPrescriptionSns(prescriptionSns);
            return Optional.ofNullable(result).map(Result::getData).orElse(Lists.newArrayList());
        } catch (Exception e) {
            log.error("[RECOMMEND服务调用异常:getAmrListByPrescriptionSns]", e);
        }
        return Lists.newArrayList();
    }
}
