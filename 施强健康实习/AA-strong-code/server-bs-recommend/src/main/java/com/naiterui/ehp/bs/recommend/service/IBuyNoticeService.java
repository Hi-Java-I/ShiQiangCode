package com.naiterui.ehp.bs.recommend.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;

/**
 * @author guoyongxiang
 * @date 2020/6/5 14:43
 * @since 1.0.0
 */
public interface IBuyNoticeService {

    /**
     * 患者处方未购提醒(已审核未支付处方)
     *
     * @param recomId 处方ID
     * @param times   当前提醒次数(第几次,首次1)
     */
    void unbuyNotice(Long recomId, Integer times) throws BusinessException;

    void removeTask(Long recomId);
}
