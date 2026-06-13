package com.naiterui.ehp.bs.patient.dao.qrcode.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.qrcode.IDoctorCustomQrcodeRelationTmpDao;
import com.naiterui.ehp.bs.patient.domain.qrcode.DoctorCustomQrcodeRelationTmp;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2018/11/20 下午4:32
 * @since 1.0.0
 */
@Repository
public class DoctorCustomQrcodeRelationTmpDaoImpl extends DefaultBaseDaoImpl<DoctorCustomQrcodeRelationTmp, Long> implements IDoctorCustomQrcodeRelationTmpDao {

    @Override
    public List<DoctorCustomQrcodeRelationTmp> findRelationByQrcode(Long qrCode) {
        String hql = " from DoctorCustomQrcodeRelationTmp where qrcodeId=?";
        List<DoctorCustomQrcodeRelationTmp> relationList = super.find(hql, qrCode);
        return relationList;
    }
}
