package com.drstrong.health.message.service.patient;

/**
 * 患者相关服务
 *
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/28
 */
public interface IPatientService {

    /**
     * 获取患者是否关注公众号
     * @param userId
     * @return
     */
    Integer getSubscribe(Long userId);

    /**
     * 初始化历史数据
     */
    void initialization();
}
