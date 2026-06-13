package com.naiterui.ehp.bs.patient.service;

import java.util.List;
import java.util.Map;

import com.naiterui.ehp.bp.domain.ConsultBill;

/**
 * 会话账单业务接口
 * @author Amber
 * @since 1.0.0
 */
public interface IConsultBillService {

    /**
     * 批量获取问诊记录的支付状态
     * IConsultBillService.getConsultBillPayStatus()
     * @Author Amber
     * @Date 2016年1月15日
     * @since 1.0.0
     * @param billIds
     * @return
     */
    Map<Long, ConsultBill> getConsultBillPayStatus(List<Long> billIds);

}
