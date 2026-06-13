package com.naiterui.ehp.bs.doctor.fegin.plus;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.eventtrace.constants.StringConstant;
import com.drstrong.health.message.remote.api.tccc.TcccServiceApi;
import com.drstrong.health.message.tccc.request.ModifySeatRequest;
import com.drstrong.health.message.tccc.request.RegisterSeatRequest;
import com.drstrong.health.message.tccc.response.TcccSeatVO;
import com.naiterui.ehp.bs.doctor.constants.StringConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 虚拟电话服务远程api装饰
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:23 2025/11/10
 * @description ：虚拟电话服务远程api装饰
 */
@Component
@Slf4j
public class TcccServiceFeignPlus {

    @Resource
    private TcccServiceApi tcccServiceApi;


    public Boolean registerOrNot(Long userId, Integer role) {
        try {
            Result<Boolean> result = tcccServiceApi.checkRegisterOrNot(userId, role);
            if (!StringConstants.STR_ZERO.equals(result.getCode())) {
                log.error("虚拟电话服务远程api装饰,获取医生端是否注册成功失败,userId:{}, role:{}, result:{}", userId, role, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("虚拟电话服务远程api装饰,获取医生端是否注册成功成功,userId:{}, role:{}, result:{}", userId, role, result);
            return result.getData();
        }catch (Exception e) {
            log.error("虚拟电话服务远程api装饰,获取医生端是否注册成功失败,userId:{}, role:{},error:{}", userId,role, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public TcccSeatVO getTcccSeatVO(Long userId, Integer role) {
        try {
            Result<TcccSeatVO> result = tcccServiceApi.getTcccSeatVO(userId, role);
            if (!StringConstants.STR_ZERO.equals(result.getCode())) {
                log.error("虚拟电话服务远程api装饰,获取医生端虚拟电话信息失败,userId:{}, role:{}, result:{}", userId, role, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("虚拟电话服务远程api装饰,获取医生端虚拟电话信息成功,userId:{}, role:{}, result:{}", userId, role, result);
            return result.getData();
        }catch (Exception e) {
            log.error("虚拟电话服务远程api装饰,获取医生端虚拟电话信息失败,userId:{}, role:{},error:{}", userId,role, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void modifySeat(ModifySeatRequest modifySeatRequest) {
        try {
            Result<Void> result = tcccServiceApi.modifySeat(modifySeatRequest);
            if (!StringConstants.STR_ZERO.equals(result.getCode())) {
                log.error("虚拟电话服务远程api装饰,修改医生端虚拟电话信息失败,modifySeatRequest:{}, result:{}", modifySeatRequest, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("虚拟电话服务远程api装饰,修改医生端虚拟电话信息成功,modifySeatRequest:{}, result:{}", modifySeatRequest, result);
        }catch (Exception e) {
            log.error("虚拟电话服务远程api装饰,修改医生端虚拟电话信息失败,modifySeatRequest:{},error:{}", modifySeatRequest, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void registerSeat(RegisterSeatRequest registerSeatRequest) {
        try {
            Result<Void> result = tcccServiceApi.registerAndSaveSeat(registerSeatRequest);
            if (!StringConstants.STR_ZERO.equals(result.getCode())) {
                log.error("虚拟电话服务远程api装饰,注册医生端虚拟电话信息失败,registerSeatRequest:{}, result:{}", registerSeatRequest, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("虚拟电话服务远程api装饰,注册医生端虚拟电话信息成功,registerSeatRequest:{}, result:{}", registerSeatRequest, result);
        }catch (Exception e) {
            log.error("虚拟电话服务远程api装饰,注册医生端虚拟电话信息失败,registerSeatRequest:{},error:{}", registerSeatRequest, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
