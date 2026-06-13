package com.drstrong.health.im.handler;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.im.domain.mongo.ChatRecord;
import com.drstrong.health.im.domain.mongo.ImGroup;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
public class CommonHandler {


    public String getMessageSummary(ChatRecord chatRecordVO) {
        String content = null;
        if (chatRecordVO != null) {
            Map<String, Object> bodies = chatRecordVO.getPayload().getBodies().get(0);
            if (bodies != null) {
                if (bodies.containsKey("textContent")) {
                    content = bodies.get("textContent").toString();
                } else if (bodies.containsKey("msg")) {
                    content = bodies.get("msg").toString();
                }
            }
        }

        if (StrUtil.isNotEmpty(content)) {
            // 截取前500个字符
            content = content.substring(0, Math.min(content.length(), 500));
        }
        return content;
    }

    public Long getUcDoctorIdByGroupInfo(ImGroup imGroup) {
        if (imGroup == null) {
            return null;
        }
        ImGroupTypeEnum groupType = ImGroupTypeEnum.getByValue(imGroup.getGroupType());
        if (groupType == null) {
            return null;
        }
        switch (groupType) {
            case DOCTOR_PATIENT_GROUP:
            case DOCTOR_TEAM_GROUP:
            case DOCTOR_PRIVATE_GROUP:
                return imGroup.getOwner();
            case PATIENT_PRIVATE_GROUP:
                return Long.valueOf(imGroup.getGroupBusinessId());
            default:
                // PATIENT_MEDICAL_GUIDE_GROUP
                return null;
        }
    }

    public Long getUcPatientIdByGroupInfo(ImGroup imGroup) {
        if (imGroup == null) {
            return null;
        }
        ImGroupTypeEnum groupType = ImGroupTypeEnum.getByValue(imGroup.getGroupType());
        if (groupType == null) {
            return null;
        }
        switch (groupType) {
            case DOCTOR_PATIENT_GROUP:
                return Long.valueOf(imGroup.getGroupBusinessId());
            case PATIENT_PRIVATE_GROUP:
            case PATIENT_MEDICAL_GUIDE_GROUP:
                return imGroup.getOwner();
            default:
                // DOCTOR_TEAM_GROUP DOCTOR_PRIVATE_GROUP
                return null;
        }
    }
}
