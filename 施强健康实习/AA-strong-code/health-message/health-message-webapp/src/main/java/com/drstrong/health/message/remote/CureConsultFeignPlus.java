package com.drstrong.health.message.remote;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.dto.cure.PhoneConsultCallBackDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.cure.ConsultReservationInfoResponse;
import com.drstrong.health.message.fegin.ICureConsultFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:24 2025/11/17
 * @description ：
 */
@Component
@Slf4j
public class CureConsultFeignPlus {

    @Resource
    private ICureConsultFeign cureConsultFeign;

    public Boolean phoneConsultCallback(PhoneConsultCallBackDTO phoneConsultCallbackDTO) {
        try {
            Result<Boolean> result = cureConsultFeign.phoneConsultCallback(phoneConsultCallbackDTO);
            if (!"0".equals(result.getCode())) {
                log.error("电话问诊回调失败,request:{},result:{}", phoneConsultCallbackDTO, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("电话问诊回调成功,request:{}, result:{}", phoneConsultCallbackDTO, result);
            return result.getData();
        }catch (Exception e) {
            log.error("电话问诊回调错误, request:{}, error:{}", phoneConsultCallbackDTO, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public ConsultReservationInfoResponse getConsultReservationInfoByConsultId(Long consultId) {
        try {
            log.info("查询咨询问诊信息接口开始，参数为：{}", consultId);
            Result<ConsultReservationInfoResponse> result = cureConsultFeign.getConsultReservationInfoByConsultId(consultId);
            if (ObjectUtil.isNotNull(result) && result.isSuccess()) {
                log.info("查询咨询问诊信息接口返回成功，返回值为：{}", JSONUtil.toJsonStr(result));
                return result.getData();
            } else {
                log.error("查询咨询问诊信息接口返回失败，返回值为：{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("查询咨询问诊信息接口异常", e);
        }
        return null;
    }
}
