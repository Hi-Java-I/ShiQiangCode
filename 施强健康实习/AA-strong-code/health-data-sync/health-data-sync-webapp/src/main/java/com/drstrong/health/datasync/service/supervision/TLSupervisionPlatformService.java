package com.drstrong.health.datasync.service.supervision;

import java.util.List;
import java.util.Set;

/**
 * @author huangpeng
 * @description TLSupervisionPlatformService
 * @since 2024/6/6
 */

public interface TLSupervisionPlatformService {

    /**
     * 推送在线咨询信息
     *
     * @param consultIds 问诊ID
     */
    void pushOnlineConsultation(List<Long> consultIds);

    /**
     * 推送在线复诊信息
     *
     * @author liuqiuyi
     * @date 2024/7/6 10:56
     */
    void pushOnlineCure(List<Long> consultIds);

    /**
     * 推送在线处方信息
     *
     * @author liuqiuyi
     * @date 2024/7/6 10:56
     */
    void pushOnlineRecom(List<Long> recomIds);

    /**
     * 推送订单处方信息
     *
     * @author liuqiuyi
     * @date 2024/7/6 10:58
     */
    void pushOnlineOrder(Set<String> orderSnList);
}
