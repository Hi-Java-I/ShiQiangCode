package com.naiterui.ehp.bs.patient.service;

/**
 * 数据管理业务service
 * @Description
 * @see

 * @version 2015年10月28日09:59:26 by Gaoll
 */
public interface IManageService {

    /**
     * 手工删除新患者注册redis缓存数据 IManageService.handleDelayMsg()

     * @Date 2015年11月30日
     * @since 1.5.0
     * @return
     */
    String handleDelayMsg();

}
