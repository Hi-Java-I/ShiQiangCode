package com.naiterui.ehp.bs.recommend.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.recommend.bean.RecomAuditLog;
import com.naiterui.ehp.bs.recommend.bo.SaveRecomAuditLogBO;

import java.util.List;
import java.util.Set;

/**
 * @author guoyongxiang
 * @date 2019-06-20 15:31
 * @since 1.0.0
 */
public interface IRecomAuditLogDao extends IEntityDao<RecomAuditLog, Long> {

    /**
     * 获取处方
     *
     * @return
     */
    RecomAuditLog findByRecomId(Long recomId);

    /**
     * 获取处方审核列表
     * @param recomIds
     * @return
     */
    List<RecomAuditLog> findByRecomIds(Set<Long> recomIds);


    /**
     * 批量保存审核日志
     *
     * @param recomAuditLogs
     */
    void batchSaveRecomAuditLog(List<SaveRecomAuditLogBO> recomAuditLogs);

    void updatePatientIdBySerialNumbers(List<String> serialNumbers, Long patientId, String patientName);
}
