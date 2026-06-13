package com.naiterui.ehp.bs.patient.dao.qrcode.impl;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.qrcode.IDoctorCustomQrcodeLogDao;
import com.naiterui.ehp.bs.patient.domain.qrcode.DoctorCustomQrcodeLog;

/**
 * 医生自定义二维码定时任务日志持久化实现层

 * @date 2018/11/22 11:17
 * @since 2.7.1
 */
@Repository
public class DoctorCustomQrcodeLogDaoImpl extends DefaultBaseDaoImpl<DoctorCustomQrcodeLog, Long> implements IDoctorCustomQrcodeLogDao {
    @Override
    public DoctorCustomQrcodeLog getByTaskId(String taskId) {
        String hql = "from DoctorCustomQrcodeLog where taskId = ?";
        DoctorCustomQrcodeLog log = super.findOne(hql, taskId);
        return log;
    }
}
