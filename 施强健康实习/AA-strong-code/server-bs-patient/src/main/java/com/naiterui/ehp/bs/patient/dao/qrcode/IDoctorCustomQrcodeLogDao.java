package com.naiterui.ehp.bs.patient.dao.qrcode;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.patient.domain.qrcode.DoctorCustomQrcodeLog;

/**
 * 医生自定义二维码定时任务日志持久化接口层
 *

 * @date 2018/11/20 14:14
 * @since 2.7.1
 */
public interface IDoctorCustomQrcodeLogDao extends IEntityDao<DoctorCustomQrcodeLog, Long> {
    /**
     * 根据业务ID获取发送日志
     * @param taskId
     * @return
     */
    DoctorCustomQrcodeLog getByTaskId(String taskId);
}
