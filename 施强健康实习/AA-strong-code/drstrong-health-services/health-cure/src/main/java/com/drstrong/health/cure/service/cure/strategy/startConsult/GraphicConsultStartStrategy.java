package com.drstrong.health.cure.service.cure.strategy.startConsult;


import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.CureConsultTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.dto.PatientStartConsultDTO;
import com.drstrong.health.cure.service.ICureConsultService;
import com.drstrong.health.cure.service.cure.ConsultStartStrategy;
import com.drstrong.health.cure.vo.consult.SimpleCureConsultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


@Service
@Slf4j
public class GraphicConsultStartStrategy implements ConsultStartStrategy {

    @Resource
    private ICureConsultService iCureConsultService;

    @Override
    public Integer getConsultType() {
        return CureConsultTypeEnum.GRAPHIC_CONSULTATION.getValue();
    }

    @Override
    public CommonResponse<SimpleCureConsultVO> startConsult(PatientStartConsultDTO dto) {
        log.info("患者发起图文咨询参数，param:{}", JSONUtil.toJsonStr(dto));
        return iCureConsultService.patientStartGraphicConsult(dto);
    }

}
