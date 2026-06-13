package com.naiterui.ehp.bs.doctor.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bp.domain.DrAuthorizeSign;
import com.naiterui.ehp.bp.support.exception.BusinessException;


/**
* 医生签名授权表
*
* @author zzw
* @date 2021-12-08 14:47:17
*/

public interface DrAuthorizeSignService extends IService<DrAuthorizeSign>{

    /**
     * 关闭签名授权
     * @param ucDoctorId
     */
    boolean closeAuthorizeSign(Long ucDoctorId) throws BusinessException;

    /**
     * 开通签名授权
     * @param doctorId
     * @return
     * @throws BusinessException
     */
    boolean openAuthorizeSign(Long doctorId) throws BusinessException;

    /**
     * 是否提醒签名授权
     * @param ucDoctorId
     * @return
     * @throws BusinessException
     */
    boolean ifRemind(Long ucDoctorId) throws BusinessException;

    /**
     * 获取签名状态
     * @param doctorId
     * @return
     * @throws BusinessException
     */
    Integer getAuthorizeSign(Long doctorId) throws BusinessException;
 }