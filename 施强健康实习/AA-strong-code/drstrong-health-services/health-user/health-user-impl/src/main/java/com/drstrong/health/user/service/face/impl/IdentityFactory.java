package com.drstrong.health.user.service.face.impl;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.user.domain.face.FaceContext;
import com.drstrong.health.user.domain.face.IdentityContext;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.drstrong.health.user.entity.DrLicenceEntity;
import com.drstrong.health.user.enums.LicenceTypeEnum;
import com.drstrong.health.user.enums.ServerErrorCodeEnum;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.doctor.IDrLicenceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/7 11:44
 */
@Service
@Slf4j
public class IdentityFactory {
    @Resource
    private IDoctorService doctorService;


    public IdentityContext getIdentityContext(FaceContext faceContext) {
        if (Boolean.TRUE.equals(faceContext.isCustomUserInfo())) {
            return new IdentityContext(faceContext.getName(), faceContext.getIdNo());
        }

        if (AccountTypeEnum.isDoctor(faceContext.getRole())) {
            List<DoctorSimpleUserInfoResponse> doctorList = doctorService.selectDoctorSimpleUserInfoByUcUserIds(Collections.singletonList(faceContext.getUcUserId()));

            if (CollUtil.isEmpty(doctorList)) {
                throw new BusinessException(ServerErrorCodeEnum.USER_NOT_EXIST);
            }

            IdentityContext identityContext = new IdentityContext(doctorList.get(0).getName(), doctorList.get(0).getIdCard());
            if (Boolean.TRUE.equals(identityContext.isIllegal())) {
                throw new BusinessException(ServerErrorCodeEnum.INCOMPLETE_IDENTITY_INFORMATION);
            } else {
                return identityContext;
            }
        } else {
            throw new UnsupportedOperationException("暂不支持");
        }
    }
}
