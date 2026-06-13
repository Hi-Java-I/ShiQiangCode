package com.naiterui.ehp.bs.doctor.remote.pro;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.finance.model.response.TaxStatusResponse;
import com.drstrong.health.finance.remote.api.DoctorSunshineIncomeRemoteApi;
import com.drstrong.health.finance.remote.api.MyIncomeRemoteApi;
import com.drstrong.health.finance.remote.api.TaxStatusRemoteApi;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.List;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/11/13
 */
@Component
@Slf4j
public class FinanceRemoteApiPlus {

    @Resource
    private MyIncomeRemoteApi incomeRemoteApi;

    @Resource
    private DoctorSunshineIncomeRemoteApi sunshineIncomeRemoteApi;

    @Resource
    private TaxStatusRemoteApi taxStatusRemoteApi;

    public Boolean judgeIsModelTwo(Long ucDoctorId) {
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            Result<Boolean> result = incomeRemoteApi.judgeIsModelTwo(ucDoctorId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                throw new BusinessException(ExceptionCodes.FAILED);
            }
        } catch (Exception e) {
            log.error("远程调用财务服务获取医生是否模式二,参数ucDoctorId:{}, e:{}", ucDoctorId, e);
            throw new BusinessException(ExceptionCodes.FAILED);
        }
    }

    public List<Long> getIncomeUpdateDoctorIds(LocalDate date) {
        try {
            Result<List<Long>> result = sunshineIncomeRemoteApi.getIncomeUpdateDoctorIds(date);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                throw new BusinessException(ExceptionCodes.FAILED);
            }
        } catch (Exception e) {
            log.error("远程调用财务服务获取模式二指定日期收入更新医生id,参数date:{}, e:{}", date, e);
            throw new BusinessException(ExceptionCodes.FAILED);
        }
    }

    public TaxStatusResponse selectByUcUserIdAndAgencyId(Long ucUserId, Integer agencyId) {
        try {
            log.info("根据户中心ID和机构ID获取税务状态，请求参数，ucUserId:{} agencyId:{}", ucUserId, agencyId);
            Result<TaxStatusResponse> result = taxStatusRemoteApi.selectByUcUserIdAndAgencyId(ucUserId, agencyId);
            log.info("根据户中心ID和机构ID获取税务状态，请求参数，ucUserId:{} agencyId:{}，返回结果:{}", ucUserId, agencyId, JsonUtils.toJSONString(result));
            if (ObjectUtil.isNotNull(result) && ObjectUtil.isNotEmpty(result.getData()) && result.isSuccess()) {
                return result.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("根据户中心ID和机构ID获取税务状态，异常信息e:", e);
            return null;
        }
    }
}
