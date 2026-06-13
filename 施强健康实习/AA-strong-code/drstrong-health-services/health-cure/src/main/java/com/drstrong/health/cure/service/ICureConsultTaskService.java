package com.drstrong.health.cure.service;

/**
 * <p>
 * 问诊 服务类
 * </p>
 *
 * @author lixing
 * @since 2021-09-05
 */
public interface ICureConsultTaskService {


    String repairUnClose(String consultIds, Integer beforeDays);
}
