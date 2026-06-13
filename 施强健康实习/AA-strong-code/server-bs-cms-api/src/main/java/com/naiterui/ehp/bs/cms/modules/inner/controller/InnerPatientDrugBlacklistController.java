package com.naiterui.ehp.bs.cms.modules.inner.controller;


import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.modules.drugblacklist.service.IPatientDrugBlacklistService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/**
 * @author zws
 * 患者药品黑名单相关
 */
@Slf4j
@Api(tags = "患者药品黑名单相关")
@RequestMapping("inner/patient/drug/blacklist")
@RestController
public class InnerPatientDrugBlacklistController {

    @Autowired
    private IPatientDrugBlacklistService patientDrugBlacklistService;


    @PostMapping("/getInDrugBlacklistByPatientIdAndSkuIds")
    public ResponseVO<List<Long>> getInDrugBlacklistByPatientIdAndSkuIds(Long patientId,
                                                                         @RequestBody List<Long> skuIds) {
        log.info("inner 获取在患者药品黑名单中的药品:patientId:{}, skuIds:{}", patientId, skuIds);
        Ensure.that(Objects.nonNull(patientId)).isTrue().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        List<Long> drugBlacklistList = patientDrugBlacklistService.getInDrugBlacklistByPatientIdAndSkuIds(patientId, skuIds);
        return PublicService.returnResponseVO(drugBlacklistList);
    }
}
