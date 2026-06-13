package com.drstrong.health.user.service.agreement;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.dto.request.AgreementResultStatusRequest;
import com.drstrong.health.user.entity.UcUserAgreementResult;
import com.drstrong.health.user.vo.AgreementVO;

import java.util.List;

/**
 * <p>
 * 用户协议结果 服务类
 * </p>
 *
 * @author lx
 * @since 2022-08-18
 */
public interface IUcUserAgreementResultService extends IService<UcUserAgreementResult> {

    Result<Integer> saveIfNotExist();

    Result<Boolean> saveIfNotExistWithParam(Long ucUserId, Integer userType);

    Result<Boolean> updateUserAgreementResult(Integer agreementResult);

    Result<Boolean> insertUserAgreementResultStatus(AgreementResultStatusRequest agreementResultStatusRequest);

    Result<List<AgreementVO>> getUserUnread(Long ucUserId, Integer userType);
}
