package com.naiterui.ehp.bs.doctor.remote.pro;

import com.alibaba.fastjson.JSONArray;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.response.cure.ReserveStatisticsResponse;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.dto.RemindDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/11/13
 */
@Component
@Slf4j
public class CureRemoteFeignPlus {

    @Resource
    private CureFeignClient cureFeignClient;

    public Boolean addIncomeRemind(List<RemindDTO> remindDTOS) {
        Ensure.that(remindDTOS).isNotEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            CommonResponse<Boolean> response = cureFeignClient.addIncomeRemind(remindDTOS);
            if (response.isSuccess() && response.getData() != null) {
                return response.getData();
            } else {
                throw new BusinessException(ExceptionCodes.FAILED);
            }
        } catch (Exception e) {
            log.error("远程调用cure服务添加医生收益提醒,参数remindDTOS:{}, e:{}", JSONArray.toJSON(remindDTOS), e);
            throw new BusinessException(ExceptionCodes.FAILED);
        }
    }

    public Integer getIncomeRemind(Long ucDoctorId) {
        Integer result = 0;
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            CommonResponse<Integer> response = cureFeignClient.getIncomeRemind(ucDoctorId);
            if (response.isSuccess() && response.getData() != null) {
                result = response.getData();
            }
        } catch (Exception e) {
            log.error("远程调用cure服务获取医生收益提醒异常,ucDoctorId:{}, e:{}", ucDoctorId, e);
        }
        return result;
    }

    public ReserveStatisticsResponse getLastDrReserveStatistics(Long ucDoctorId) {
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            CommonResponse<ReserveStatisticsResponse> response = cureFeignClient.getLastDrReserveStatistics(ucDoctorId);
            if (response.isSuccess() && response.getData() != null) {
                return response.getData();
            }
        } catch (Exception e) {
            log.error("远程调用cure服务查询最近的一条消息：明日预约复诊异常,ucDoctorId:{}, e:{}", ucDoctorId, e);
        }
        return null;
    }

}
