package com.drstrong.health.assistant.strategy.smsTemplate.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.enums.SmsTemplateEnum;
import com.drstrong.health.assistant.model.request.smsTemplate.PatientTwoTemplateReq;
import com.drstrong.health.assistant.strategy.smsTemplate.ISmsTemplateStrategy;
import com.drstrong.health.assistant.util.DesensitizationUtils;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2024/10/24 17:16
 */
@Slf4j
@Component("PatientSixTemplate")
public class PatientSixTemplateImpl implements ISmsTemplateStrategy {
    @Resource
    private DoctorFacade doctorFacade;

    @Override
    public String getTemplateContent(JSONObject templateParas) {
        // 转化获取短信变量
        String[] datas = getTemplateParas(templateParas);
        return SmsTemplateUtil.replacePlaceholders(SmsTemplateEnum.PATIENT_THREE.getTemplateContent(), datas);
    }

    @Override
    public String[] getTemplateParas(JSONObject templateParas) {
        PatientTwoTemplateReq req = JSONObject.toJavaObject(templateParas, PatientTwoTemplateReq.class);
        String[] datas = null;
        String urlMid = StrUtil.isNotEmpty(req.getMid()) ? "?mid=" + req.getMid() : "";
        if (req != null && req.getDoctorUcId() != null) {
            // 该变量长度对最多只能有20个字符，不然会发送失败，异常码E200028
            DoctorVO doctorVO = doctorFacade.selectByUcUserId(req.getDoctorUcId()).getData();
            String hospital = Objects.nonNull(req.getHospitalId()) && StrUtil.isNotEmpty(doctorVO.getHospitalName()) ? doctorVO.getHospitalName() : "";
            hospital = hospital.replaceAll("（.*?）", "").replaceAll("\\(.*?\\)", "");
            if (hospital.endsWith("医院")) {
                hospital = hospital.substring(0, hospital.length() - 2);
            }
            if (hospital.length() > 20) {
                hospital = hospital.substring(0, 20);
            }
            String doctorName = doctorVO.getName();
            datas = new String[]{hospital, doctorName, urlMid};
        } else {
            datas = new String[]{"", "您", urlMid};
        }
        return datas;
    }

    @Override
    public String desensitizationSmsInfo(String smsInfo) {
        //链接过敏 防止健管自己点击链接触达
        if (StringUtils.isBlank(smsInfo)) {
            return smsInfo;
        }
        return DesensitizationUtils.desensitizeURL(smsInfo);
    }
}