package com.naiterui.ehp.bs.patient.dao.qrcode;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.patient.domain.qrcode.DoctorCustomQrcode;

/**
 * 医生自定义二维码持久化接口层
 *

 * @date 2018/11/20 14:14
 * @since 2.7.1
 */
public interface IDoctorCustomQrcodeDao extends IEntityDao<DoctorCustomQrcode, Long> {
    /**
     * 根据id获取二维码
     *
     * @param id
     *
     * @return
     */
    DoctorCustomQrcode getValidById(Long id);

    /**
     * 根据医生ID获取邀请患者二维码
     *
     * @param doctorId
     *
     * @return
     */
    DoctorCustomQrcode getPrivateQrcodeByDoctorId(Long doctorId);

    /**
     * 获取所有私人医生二维码
     *
     * @return
     */
    List<DoctorCustomQrcode> getAllPrivateQrcodeWithUnfixedStrategy();
}
