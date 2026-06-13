package com.naiterui.ehp.bs.patient.service.backLog.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.enums.PatientBacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.PatientBacklogOperationEnum;
import com.drstrong.health.common.mq.PatientBacklogMqMsg;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.patient.feign.EmrFeginClient;
import com.naiterui.ehp.bs.patient.feign.RecomFeginClient;
import com.naiterui.ehp.bs.patient.service.BacklogService;
import com.naiterui.ehp.bs.patient.service.backLog.BackLogBaseFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author huangpeng
 * @description 补充诊疗记录处理类
 * @since 2025/8/1
 */
@Slf4j
@Service
public class SupplementaryMedicalRecordFacadeImpl implements BackLogBaseFacade {

    @Resource
    private BacklogService backlogService;

    @Resource
    private EmrFeginClient emrFeginClient;

    @Resource
    private RecomFeginClient recomFeginClient;

    @Override
    public PatientBacklogBusinessTypeEnum getBacklogBusinessType() {
        return PatientBacklogBusinessTypeEnum.SUPPLEMENTARY_MEDICAL_RECORD;
    }

    @Override
    public void handleBacklog(PatientBacklogMqMsg patientBacklogMqMsg) {
        log.info("患者处理补充诊疗记录待办 patientBacklogMqMsg:{}", JSON.toJSONString(patientBacklogMqMsg));
        switch (PatientBacklogOperationEnum.getEnumByValue(patientBacklogMqMsg.getBacklogOperation())) {
            case CREATE_SUPPLEMENTARY_MEDICAL_RECORD:
                backlogService.saveBacklog(patientBacklogMqMsg);
                break;
            case COMPLETE_SUPPLEMENTARY_MEDICAL_RECORD:
                backlogService.completeBacklog(patientBacklogMqMsg);
                break;
            case EXPIRE_SUPPLEMENTARY_MEDICAL_RECORD:
                // 如果补充诊疗记录或者开方了，不再失效
                // 设置时间范围：7天前到今天
                Calendar calendar = Calendar.getInstance();
                Date to = new Date();
                calendar.setTime(to);
                calendar.add(Calendar.DAY_OF_MONTH, -7);
                Date from = calendar.getTime();

                Long ucDoctorId = Long.valueOf(patientBacklogMqMsg.getBusinessId());
                Long ucPatientId = patientBacklogMqMsg.getUcOwnerId();
                PatientDiseaseRequest request = new PatientDiseaseRequest();
                request.setUcPatientId(ucPatientId);
                request.setUcDoctorId(ucDoctorId);
                request.setCreateAtFrom(from);
                request.setCreateAtTo(to);

                ResponseVO<PatientDiseaseDTO> result = emrFeginClient.selectByPatientDiseaseRequest(request);
                log.info("上传门诊病历诊疗记录返回result：{}", result);
                if (ObjectUtil.isNotNull(result) && ObjectUtil.equals(0, result.getCode()) && CollectionUtil.isNotEmpty(result.getData())) {
                    log.warn("上传门诊病历存在诊疗记录result：{}", result);
                    return;
                }

                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                List<MedicationRecommendDTO> recommendData = recomFeginClient.getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(ucDoctorId, ucPatientId, simpleDateFormat.format(from), simpleDateFormat.format(to));
                log.info("上传门诊病历开方数据返回recommendData:{}", recommendData);
                if (CollectionUtil.isNotEmpty(recommendData)) {
                    log.warn("上传门诊病历存在开方recommendData：{}", recommendData);
                    return;
                }
                backlogService.expireBacklog(patientBacklogMqMsg);
                break;
            default:
                log.error("未找到匹配的待办操作类型");
                break;
        }
    }

}
