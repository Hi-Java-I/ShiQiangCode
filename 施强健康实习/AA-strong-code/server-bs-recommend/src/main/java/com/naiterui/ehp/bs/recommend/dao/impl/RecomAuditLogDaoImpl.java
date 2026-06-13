package com.naiterui.ehp.bs.recommend.dao.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.utils.DateUtil;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomInfo;
import com.naiterui.ehp.bs.recommend.bo.SaveRecomAuditLogBO;
import com.naiterui.ehp.bs.recommend.func.RecomSettingFunc;
import com.naiterui.ehp.bs.recommend.mapper.RecomAuditLogMapper;
import com.naiterui.ehp.bs.recommend.vo.crm.CrmRecomSettingVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.recommend.bean.RecomAuditLog;
import com.naiterui.ehp.bs.recommend.dao.IRecomAuditLogDao;

import javax.annotation.Resource;

/**
 * @author guoyongxiang
 * @date 2019-06-20 15:33
 * @since 1.0.0
 */
@Repository
@Slf4j
public class RecomAuditLogDaoImpl extends DefaultBaseDaoImpl<RecomAuditLog, Long> implements IRecomAuditLogDao {

    @Resource
    private RecomAuditLogMapper recomAuditLogMapper;

    @Resource
    private RecomSettingFunc recomSettingFunc;

    @Override
    public RecomAuditLog findByRecomId(Long recomId) {
        List<RecomAuditLog> logs = super.find("from RecomAuditLog where recomId=?", recomId);
        if (logs.size() > 0) {
            return logs.get(0);
        }
        return null;
    }

    @Override
    public List<RecomAuditLog> findByRecomIds(Set<Long> recomIds) {
        if (CollectionUtils.isNotEmpty(recomIds)) {
            String idsStr = StringUtil.convertCollection(recomIds);
            return super.find("from RecomAuditLog where recomId in (" + idsStr + ")");
        }
        return new ArrayList<>();
    }


    @Override
    public void batchSaveRecomAuditLog(List<SaveRecomAuditLogBO> recomAuditLogs) {
        if (CollUtil.isEmpty(recomAuditLogs)) {
            return;
        }
        CrmRecomSettingVO settingVO = recomSettingFunc.getSetting();
        Date now = DateUtil.getCurrentDate();
        List<RecomAuditLog> auditLogs = Lists.newArrayListWithCapacity(recomAuditLogs.size());
        for (SaveRecomAuditLogBO recom : recomAuditLogs) {
            RecomAuditLog auditLog = new RecomAuditLog();
            auditLog.setRecomId(recom.getRecomId());
            auditLog.setSerialNumber(recom.getSerialNumber());
            auditLog.setStatus(RecomAuditLog.AUDIT_STATUS_PENDING);
            auditLog.setAuditType(settingVO.getAudit());
            auditLog.setDoctorId(recom.getDoctorId());
            auditLog.setDoctorName(recom.getDoctorName());
            auditLog.setPatientId(recom.getPatientId());
            auditLog.setPatientName(recom.getPatientName());
            auditLog.setCreatedAt(now);
            auditLog.setAuditTime(now);
            auditLog.setCreatedBy("system");
            auditLogs.add(auditLog);
        }
        recomAuditLogMapper.batchSaveAuditLog(auditLogs);
    }

    @Override
    public void updatePatientIdBySerialNumbers(List<String> serialNumbers, Long patientId, String patientName) {
        log.info("修改处方审核日志实例患者id, serialNumbers:{}, patientId:{}, patientName:{}", serialNumbers, patientId, patientName);
        if (CollectionUtil.isEmpty(serialNumbers)) {
            log.error("updatePatientIdBySerialNumbers serialNumbers is empty");
            return;
        }
        String serialNumberList = serialNumbers.stream()
                .map(s -> "'" + s + "'")
                .collect(Collectors.joining(","));
        String sql = "update recom_audit_log set patient_id=?, patient_name=?, changed_at=now()" +
                " where serial_number in (" + serialNumberList + ")";
        super.executeSQL(sql, patientId, patientName);
    }
}
