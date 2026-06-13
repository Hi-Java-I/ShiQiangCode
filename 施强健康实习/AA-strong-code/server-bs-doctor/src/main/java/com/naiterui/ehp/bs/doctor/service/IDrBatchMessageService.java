package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;

public interface IDrBatchMessageService {


    /**
     * 删除群发消息
     *
     * @param doctorId
     *
     * @Author YongYang
     * @Date 2017年3月2日
     * @since 1.0.0
     */
    void delete(Long doctorId, String messageId) throws BusinessException;



}
