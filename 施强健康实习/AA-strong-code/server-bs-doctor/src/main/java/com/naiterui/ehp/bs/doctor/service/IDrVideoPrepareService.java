package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bs.doctor.prodocl.DrReserveSetting;

/**
 * 医生出诊信息预备数据，业务接口
 * @author Amber
 * @since 1.0.0
 */
public interface IDrVideoPrepareService {

    /**
     * 初始化医生指定日期的预备数据，针对医生开启视频服务
     * IDrVideoPrepareService.saveInitVideoPrepareInfo()
     * @Author Amber
     * @Date 2016年8月6日
     * @since 1.0.0
     * @param doctorId
     * @param drReserveSetting
     */
    void saveInitDrVideoPrepareInfo(Long doctorId, DrReserveSetting drReserveSetting);



}
