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
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Author: zsy
 * @Date: 2024/10/14 9:34
 */
@Slf4j
@Component("PatientTwoTemplate")
public class PatientTwoTemplateImpl implements ISmsTemplateStrategy {
    @Resource
    private DoctorFacade doctorFacade;

    @Override
    public String getTemplateContent(JSONObject templateParas) {
        // 转化获取短信变量
        String[] datas = getTemplateParas(templateParas);
        return SmsTemplateUtil.replacePlaceholders(SmsTemplateEnum.PATIENT_TWO.getTemplateContent(), datas);
    }

    @Override
    public String[] getTemplateParas(JSONObject templateParas) {
        PatientTwoTemplateReq req = JSONObject.toJavaObject(templateParas, PatientTwoTemplateReq.class);
        String[] datas = null;
        if (req != null && req.getDoctorUcId() != null) {
            // 该变量长度对最多只能有20个字符，不然会发送失败，异常码E200028
            DoctorVO doctorVO = doctorFacade.selectByUcUserId(req.getDoctorUcId()).getData();
            String hospital = Objects.nonNull(req.getHospitalId()) && StrUtil.isNotEmpty(doctorVO.getHospitalName()) ? doctorVO.getHospitalName() : "";
            // 截取姓名中的姓
            String firstName = doctorVO.getName().substring(0, 1) + "医生";
            String departmentName = StrUtil.isEmpty(doctorVO.getDepartmentName()) ? "" : doctorVO.getDepartmentName();
            datas = new String[]{hospital + departmentName + firstName};
        } else {
            datas = new String[]{"您"};
        }
        return datas;
    }


    @Override
    public String desensitizationSmsInfo(String smsInfo) {
        //链接过敏
        if (StringUtils.isBlank(smsInfo)) {
            return smsInfo;
        }
        return DesensitizationUtils.desensitizeURL(smsInfo);
    }
}
