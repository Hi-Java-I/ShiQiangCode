package com.naiterui.ehp.bs.recommend.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;

import java.io.IOException;

/**
 * @author guoyongxiang
 * @date 2019-07-26 15:32
 * @since 1.0.0
 */
public interface IRecomEsignPharmacistService {

    /**
     * 创建药师用户(含电子签名用户注册)
     *
     * @param pharmacistId
     * @param idCard
     * @param name
     * @param phone
     */
    void addUser(Long pharmacistId, String idCard, String name, String phone,Integer agencyId) throws IOException, BusinessException;

    /**
     * 设置药师签名密码
     * @param pharmacistId
     * @param signPwd
     * @throws BusinessException
     */
    void setPhPwd(Long pharmacistId, String signPwd) throws BusinessException;
}
