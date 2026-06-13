
package com.drstrong.health.cure.service;

import com.drstrong.health.common.model.CommonResponse;

import java.util.Date;

/**
 * @description: 群组service
 * @author: xushaohua
 * @date: 2021-8-5
 */

public interface InitService {

//    CommonResponse batchInitCureConsult();
//
//    CommonResponse handleRedis();
//
//    CommonResponse handleWrongPrice();


    // 修复2022.1.14未关闭的问诊数据
    CommonResponse repairConsultData(Long consultId);

    CommonResponse refundConsultData(String orderNos);

    // 问诊表添加互联网医院属性，修复旧数据，旧数据按患者所在医院
    CommonResponse repairConsultInternetHospital(Long consultId, Date deadline, int limit);

    /**
     * 修复数据，处理oldPatientId 和 agencyId 字段
     * @return
     */
    CommonResponse reserveCureRepair();

    CommonResponse<Long> reserveRelationInit();
}

