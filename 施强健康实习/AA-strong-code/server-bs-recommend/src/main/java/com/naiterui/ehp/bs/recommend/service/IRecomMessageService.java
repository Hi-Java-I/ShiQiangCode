package com.naiterui.ehp.bs.recommend.service;

import java.util.List;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;

/**
 * @Description 处方消息
 * @Author gongbaoqiang
 * @Date 2020/5/14 1:43 PM
 */
public interface IRecomMessageService {

    void sendPtMessage(Long doctorId, Long patientId, Long recomId, List<MedicationRecomDetail> recomDetailList) throws BusinessException;
}
