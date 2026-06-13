package com.naiterui.ehp.bs.patient.dao.qrcode;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.patient.domain.qrcode.DoctorCustomQrcodeRelationTmp;

/**
 * <pre>
 * 二维码医生对应关系
 * </pre>
 *
 * @author fangguanhong
 * @date 2018/11/20 下午4:11
 * @since 1.0.0
 */
public interface IDoctorCustomQrcodeRelationTmpDao extends IEntityDao<DoctorCustomQrcodeRelationTmp, Long> {

    /**
     * 根据二维码ID获取医生关联关系记录
     *
     * @param qrCode
     *
     * @return
     */
    List<DoctorCustomQrcodeRelationTmp> findRelationByQrcode(Long qrCode);
}
