package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bp.domain.Doctor;


/**
 * 医生已开启服务项目相关业务接口
 *
 * @author Amber
 * @since 1.0.0
 */
public interface IDrSerItemsService {



    /**
     * 医生注册时初始化医生已开通服务项目，默认开通图文咨询
     * IDrSerItemsService.saveInitServiceItems()
     *
     * @param doctor
     *
     * @Author Amber
     * @Date 2016年7月29日
     * @since 1.0.0
     */
    void saveInitServiceItems(Doctor doctor);




}
