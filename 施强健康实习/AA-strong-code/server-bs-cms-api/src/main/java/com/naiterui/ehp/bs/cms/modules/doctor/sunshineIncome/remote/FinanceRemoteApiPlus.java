package com.naiterui.ehp.bs.cms.modules.doctor.sunshineIncome.remote;


import cn.strong.common.base.Page;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.DoctorIncomeSearchRequest;
import com.drstrong.health.finance.model.response.DoctorSunshineIncomeResponse;
import com.drstrong.health.finance.remote.api.DoctorSunshineIncomeRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/11/13
 */
@Component
@Slf4j
public class FinanceRemoteApiPlus {

    @Resource
    private DoctorSunshineIncomeRemoteApi sunshineIncomeRemoteApi;

    public Page<DoctorSunshineIncomeResponse> searchIncomeDetail(DoctorIncomeSearchRequest request) {
        Ensure.that(request).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            Result<Page<DoctorSunshineIncomeResponse>> pageResult = sunshineIncomeRemoteApi.searchIncomeDetail(request);
            if (pageResult.isSuccess() && pageResult.getData() != null) {
                return pageResult.getData();
            } else {
                log.error("invoke searchIncomeDetail an error occurred! pageResult:{}", pageResult);
                return new Page<>();
            }
        } catch (Exception e) {
            log.error("invoke searchIncomeDetail an error occurred! e:{}", e);
            return new Page<>();
        }
    }
}
