package com.naiterui.ehp.bs.patient.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.bo.patient.ConsultActivityOrderBO;
import com.naiterui.ehp.bp.bo.payment.NotifyBusinessPayBO;
import com.naiterui.ehp.bp.bo.payment.NotifyBusinessRefundBO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.patient.bo.OpenConsultSessionInfoBO;
import com.naiterui.ehp.bs.patient.domain.ConsultActivityMessage;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.patient.vo.consultactivity.ConsultActivityParamVO;
import com.naiterui.ehp.bs.patient.vo.consultactivity.ConsultActivityReturnVO;
import com.naiterui.ehp.bs.patient.vo.consultactivity.ConsultActivityVO;
import com.naiterui.ehp.bs.patient.vo.doctor.ConsultCommentVO;
import com.naiterui.ehp.bs.patient.vo.doctor.DoctorVO;

public interface IConsultActivityService {

    /**
     * 绑定医生
     * IConsultActivityService.bindDoctor()
     * @Author lichaopi
     * @Date 2018年3月19日
     * @since 1.0.0
     * @param doctorId
     * @param patientId
     * @throws BusinessException
     */
    void bindDoctor(Long doctorId, Long patientId) throws BusinessException;
}
