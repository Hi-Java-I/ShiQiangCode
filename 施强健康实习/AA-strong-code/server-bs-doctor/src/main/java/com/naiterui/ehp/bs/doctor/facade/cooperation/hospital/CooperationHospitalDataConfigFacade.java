package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;


import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.HospitalDataConfigVO;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.DataConfigDetailRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.DataConfigRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.DataConfigUseStateRequest;

import java.util.List;

/**
 * @author Administrator
 */

public interface CooperationHospitalDataConfigFacade{

    /**
     * 数据配置-合作医院列表
     * @param ucUserId 当前用户id
     * @param searchHospitalName 查询医院名称
     * @return List<HospitalInfoVO>
     */
    List<HospitalDataConfigVO> getHospitalInfoList(Long ucUserId, String searchHospitalName);


    /**
     * 数据配置-合作医院列表-启用记录
     * @param ucUserId 当前用户id
     * @param hospitalName 查询医院名称
     * @return List<HospitalDataConfigVO>
     */
    List<HospitalDataConfigVO> getHospitalOpenRecordList(Long ucUserId,String hospitalName);

    /**
     * 更新数据配置状态
     * @param dataConfigUseStateRequest
     * @param ucUserId 当前用户id
     * @param useType  使用类型
     */
    void updateHospitalDataConfigUseState(DataConfigUseStateRequest dataConfigUseStateRequest, Long ucUserId,Integer useType);

    /**
     * 批量保存数据配置记录
     * @param ucUserId 当前登录用户id
     * @param dataConfigDetailRequest
     * @param configType 合作模式
     */
    void saveHospitalDataConfig(Long ucUserId, DataConfigDetailRequest dataConfigDetailRequest, Integer configType);

}
