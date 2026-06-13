package com.drstrong.health.cure.service.cure.strategy.startConsult;


import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.CureConsultTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.dto.ConsultParamDTO;
import com.drstrong.health.cure.dto.PatientStartConsultDTO;
import com.drstrong.health.cure.entity.ConsultReservationInfo;
import com.drstrong.health.cure.entity.MedicalConditionDescriptionEntity;
import com.drstrong.health.cure.entity.cure.ConsultFeeConfigEntity;
import com.drstrong.health.cure.service.ICureConsultService;
import com.drstrong.health.cure.service.cure.ConsultStartStrategy;
import com.drstrong.health.cure.vo.consult.SimpleCureConsultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Optional;

@Slf4j
@Component
public class VideoConsultStartStrategy implements ConsultStartStrategy {

    @Resource
    private ICureConsultService iCureConsultService;

    @Override
    public Integer getConsultType() {
        return CureConsultTypeEnum.VIDEO_CONSULTATION.getValue();
    }

    @Override
    public CommonResponse<SimpleCureConsultVO> startConsult(PatientStartConsultDTO dto) {
        log.info("患者发起视频咨询参数，param:{}", JSONUtil.toJsonStr(dto));
        return iCureConsultService.patientStartVideoConsult(dto);
    }

}
