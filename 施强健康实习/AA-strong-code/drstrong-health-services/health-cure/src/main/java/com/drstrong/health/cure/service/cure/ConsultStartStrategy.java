package com.drstrong.health.cure.service.cure;


import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.dto.PatientStartConsultDTO;
import com.drstrong.health.cure.vo.consult.SimpleCureConsultVO;

public interface ConsultStartStrategy {

    /** 返回策略支持的类型 */
    Integer getConsultType();

    /**
     * 处理患者发起问诊
     * @param dto
     * @return
     */
    CommonResponse<SimpleCureConsultVO> startConsult(PatientStartConsultDTO dto);
}
