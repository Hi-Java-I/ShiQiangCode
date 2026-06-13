package com.naiterui.ehp.bs.doctor.utils;

import com.drstrong.health.finance.remote.api.EsignApi;
import com.drstrong.health.finance.remote.api.TaxStatusRemoteApi;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bs.doctor.fegin.RecomFeginClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/14
 */
@Slf4j
@Component
public class EsignUtil {

    @Resource
    private EsignApi esignApi;
    @Resource
    private RecomFeginClient recomFeginClient;
    @Resource
    private TaxStatusRemoteApi taxStatusRemoteApi;


    public void eSignRebuild(Doctor doctor, Integer agencyId) {
        //重新生成合同个人签章
        esignApi.eSignRebuild(doctor.getId(), doctor.getName());
        //重新生成处方签章
        recomFeginClient.eSignSealModify(doctor.getId(), doctor.getName(), agencyId);
        //变更企业
        taxStatusRemoteApi.agencyModify(doctor.getUcUserId(), agencyId);
    }

}
