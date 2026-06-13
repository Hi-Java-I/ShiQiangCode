package com.drstrong.health.gateway.service;

import cn.dev33.satoken.stp.StpInterface;
import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.constant.SessionConstants;
import com.drstrong.health.satoken.at.StpAssistantUtil;
import com.drstrong.health.satoken.at.StpDoctorUtil;
import com.drstrong.health.satoken.at.StpPatientUtil;
import com.drstrong.health.satoken.enums.LoginTypeEnum;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StpInterfaceImpl implements StpInterface {
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return getBySessionType(loginId, loginType, SessionConstants.PERMISSIONS);
    }

    /**
     *
     * @param loginId
     * @param loginType
     * @return
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return getBySessionType(loginId, loginType, SessionConstants.ROLES);
    }


    private List<String> getBySessionType(Object loginId, String loginType, String sessionType) {
        if (LoginTypeEnum.isPatient(loginType)) {
            return StpPatientUtil.getSessionByLoginId(loginId).get(sessionType, CollUtil.newLinkedList());
        } else if (LoginTypeEnum.isDoctor(loginType)) {
            return StpDoctorUtil.getSessionByLoginId(loginId).get(sessionType, CollUtil.newLinkedList());
        } else if (LoginTypeEnum.isAssistant(loginType)) {
            return StpAssistantUtil.getSessionByLoginId(loginId).get(sessionType, CollUtil.newLinkedList());
        } else {
            return CollUtil.newLinkedList();
        }
    }
}
