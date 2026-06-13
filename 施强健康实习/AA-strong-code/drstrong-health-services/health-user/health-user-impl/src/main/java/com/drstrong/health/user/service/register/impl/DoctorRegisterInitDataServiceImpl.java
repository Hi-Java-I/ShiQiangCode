package com.drstrong.health.user.service.register.impl;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.dto.request.AgreementResultStatusRequest;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.enums.AgreementResultEnum;
import com.drstrong.health.user.enums.TemplateCodeEnum;
import com.drstrong.health.user.service.agreement.IUcUserAgreementResultService;
import com.drstrong.health.user.service.register.IRegisterInitDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Arrays;

@Service
@Slf4j
public class DoctorRegisterInitDataServiceImpl implements IRegisterInitDataService {

    @Resource
    private IUcUserAgreementResultService ucUserAgreementResultService;
    /**
     * 目前医生初始化还是在医生端老逻辑做，后续迁移到用户中心实现
     * @param ucUser
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> initData(UcUserEntity ucUser) {

        // 注册成功需要已读协议
        /**
         * PRIVACY_POLICY("A-YSZC","隐私政策"),
         * SERVICE_AGREEMENT("A-FWXY","服务协议"),
         */
        try {
            AgreementResultStatusRequest request = new AgreementResultStatusRequest();
            request.setAgreementResult(AgreementResultEnum.AGREED.getValue());
            request.setAgreementCodeList(Arrays.asList(TemplateCodeEnum.PRIVACY_POLICY.getCode(), TemplateCodeEnum.SERVICE_AGREEMENT.getCode()));
            request.setUcUserId(ucUser.getId());
            request.setRoleId(AccountTypeEnum.DOCTOR.getValue());
            ucUserAgreementResultService.insertUserAgreementResultStatus(request);
        } catch (Exception e) {
            log.error("新增已读隐协议:{}, 协议：{}, 异常， ucUserId:{}, role:{}",
                    TemplateCodeEnum.PRIVACY_POLICY.getName(),
                    TemplateCodeEnum.SERVICE_AGREEMENT.getName(),
                    ucUser.getId(),
                    AccountTypeEnum.DOCTOR.getDescription(),
                    e);
        }
        return Result.success();
    }
}
