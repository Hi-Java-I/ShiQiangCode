package com.naiterui.ehp.bs.recommend.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;

public interface ISaveToCrmService {

    /**
     * 购药咨询信息同步CRM系统
     * ISaveToCrmService.saveToCrm()
     * @Author mudou
     * @Date 2017年8月28日
     * @since 2.9.0
     * @param requireId 购药咨询id
     * @param status 审核状态 1-未确认 2-已确认 3-已下单
     * @param pushStatus 推送状态 1-新增 2-修改
     * @param orderNo 订单编号
     * @param orderId 订单ID
     * @throws BusinessException
     */
    void saveToCrm(Long requireId, int status, String pushStatus, String orderNo, Long orderId) throws BusinessException;
}
