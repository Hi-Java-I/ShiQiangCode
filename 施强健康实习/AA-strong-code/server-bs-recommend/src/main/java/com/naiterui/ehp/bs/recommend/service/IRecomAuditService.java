package com.naiterui.ehp.bs.recommend.service;

import com.naiterui.ehp.bp.bo.recommend.param.RecomAuditParamBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.RecomAuditLog;
import com.naiterui.ehp.bs.recommend.bean.RecomEsignPharmacist;

import java.util.List;
import java.util.Set;

/**
 * @author guoyongxiang
 * @date 2019-06-20 14:56
 * @since 1.0.0
 */
public interface IRecomAuditService {

    /**
     * 处方审核
     *
     * @param auditParamBO
     * @param operator
     */
    void audit(RecomAuditParamBO auditParamBO, String operator) throws BusinessException;

    /**
     * 处方审核开关设置
     *
     * @param auditType
     * @param remark
     */
    void auditConfig(Integer auditType, String remark, String operator);

    /**
     * 药师签名
     *
     * @param recomId
     * @param user
     * @param signPwd
     *
     * @throws BusinessException
     */
    void pharmacistSign(Long recomId, RecomEsignPharmacist user, String signPwd) throws BusinessException;

    /**
     * 根据处方id查询审核信息
     *
     * @author liuqiuyi
     * @date 2024/9/11 10:35
     */
    List<RecomAuditLog> listRecomAuditLogByRecommendIds(Set<Long> recommendIds);
}
