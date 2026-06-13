package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;

public interface IInvterLogService {

    /**
     * <保存用户信息>
     * <详细描述>
     *
     * @param doctorId  医生id
     * @param relatType 关联类型
     * @param relatId   关联id
     * @param commCode  推荐码 void <返回值描述>
     *
     * @Throws 异常信息
     * @History 2015年6月28日 下午10:35:37 by chenlin
     */
    void saveInvterLog(Long doctorId, String doctorName, Integer relatType, Long relatId, String commCode) throws BusinessException;


    /**
     * 根据医生ID获取上级商务代表ID
     * IInvterLogService.getParentIdByDoctorId()
     *
     * @param doctorId
     *
     * @return
     *
     * @author fangguanhong
     * @Date 2018年4月26日
     * @since 1.0.0
     */
    Long getParentIdByDoctorId(Long doctorId);



}
