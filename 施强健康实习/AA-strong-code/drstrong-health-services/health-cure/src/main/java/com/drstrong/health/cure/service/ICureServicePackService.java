package com.drstrong.health.cure.service;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.dto.CureServicePackModelDTO;
import com.drstrong.health.cure.enums.CureServiceEnum;
import com.drstrong.health.cure.vo.servicepack.CureDefaultServicePackVO;
import com.drstrong.health.cure.vo.servicepack.CureMyServicePackVO;
import com.drstrong.health.cure.vo.servicepack.CureReserveVO;

import java.util.List;
import java.util.Map;


/**
 * @author xialiang
 * @Description
 * @date Created in 9:58 2021/9/7
 */
public interface ICureServicePackService {
    /**
     * 我的医生中展示服务包
     * 已购买的需要展示为查看详情
     * 未购买的需要展示为去购买
     * @param hospitalIdList
     * @param patientUserId
     * @return
     */
    CommonResponse<Map<Integer, List<CureServicePackModelDTO>>> checkServiceOn(List<Integer> hospitalIdList, Long patientUserId);

    /**
     * 查询医院的服务包
     * 查看服务包中默认服务及医生信息
     * @param packId
     * @return
     */
    CommonResponse<CureDefaultServicePackVO> getDefaultServicePack(Long packId);

    /**
     * 我的服务
     * @param packId
     * @param ucPatientId
     * @return
     */
    CommonResponse<CureMyServicePackVO> myServicePackage(Long packId, Long ucPatientId);


    /**
     * 预约
     * 落库完成后推送一条消息
     * @param cureReserveVO
     * @return
     */
    CommonResponse<Integer> reserve(CureReserveVO cureReserveVO);

    /**
     * 保存问诊服务使用记录
     */
    Integer saveServiceUsageRecord(Long businessId,
                                   Long serviceBoughtId,
                                   CureServiceEnum cureServiceEnum);

    /**
     * 查询服务是否可用 ucDoctorId 和 hospitalId 选填一个
     * @param ucPatientId
     * @param ucDoctorId
     * @param hospitalId
     * @param cureServiceEnum {@link com.drstrong.health.cure.enums.CureServiceEnum}
     * @return
     */
    Long serviceIsAvailable(Long ucPatientId, Long ucDoctorId, Integer hospitalId, CureServiceEnum cureServiceEnum);
}
