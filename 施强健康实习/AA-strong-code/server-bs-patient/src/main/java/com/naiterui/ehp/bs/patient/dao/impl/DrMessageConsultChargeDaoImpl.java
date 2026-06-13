package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrMessageConsultCharge;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IDrMessageConsultChargeDao;

/**
 * 医生图文咨询收费持久层
 * @author guoyongxiang
 * @since 2.7.0
 */
@Repository
public class DrMessageConsultChargeDaoImpl extends DefaultBaseDaoImpl<DrMessageConsultCharge,Long> implements IDrMessageConsultChargeDao {

    /**
     * @Author guoyongxiang
     * @Date 2017年3月31日
     * @since 2.7.0
     * @param patientId
     * @param doctorId
     * @return
     * @see com.naiterui.ehp.bs.patient.dao.IDrMessageConsultChargeDao#getChargeById(java.lang.Long,
     *      java.lang.Long)
     */
    @Override
    public Integer getChargeById(Long doctorId, Long patientId) {
        List<DrMessageConsultCharge> chargeList = this.find("from DrMessageConsultCharge where chargePK.doctorId=? and chargePK.patientId=?",
                                                            doctorId, patientId);
        if (chargeList != null && !chargeList.isEmpty()) {
            return chargeList.get(0).getCharge();
        }
        DrMessageConsultCharge drMessageConsultCharge = this.findOne("from DrMessageConsultCharge where chargePK.doctorId=? and chargePK" +
                ".patientId=?", doctorId, 0L);
        if (drMessageConsultCharge != null) {
            return drMessageConsultCharge.getCharge();
        }
        return 0;
    }

    /**
     * @Author guoyongxiang
     * @Date 2017年3月31日
     * @since 2.7.0
     * @param patientId
     * @param doctorIds
     * @return
     * @see com.naiterui.ehp.bs.patient.dao.IDrMessageConsultChargeDao#getChargeListByPatientId(java.lang.Long,
     *      java.util.List)
     */
    @Override
    public Map<Long, Integer> getChargeListByPatientId(Long patientId, List<Long> doctorIds) {

        String doctorIdStr = StringUtil.convertCollection(doctorIds);
        List<DrMessageConsultCharge> chargeList = this
                .find("from DrMessageConsultCharge where chargePK.patientId=? and chargePK.doctorId in(" + doctorIdStr + ")", patientId);

        Map<Long, Integer> doctorMap = new HashMap<>();

        if (chargeList != null && !chargeList.isEmpty()) {
            for (DrMessageConsultCharge charge : chargeList) {
                doctorMap.put(charge.getChargePK().getDoctorId(), charge.getCharge());
            }
        }

        chargeList = this
                .find("from DrMessageConsultCharge where chargePK.patientId=? and chargePK.doctorId in(" + doctorIdStr + ")", 0L);
        if (CollectionUtils.isNotEmpty(chargeList)){
            for (DrMessageConsultCharge charge : chargeList) {
                if (doctorMap.get(charge.getChargePK().getDoctorId()) == null){
                    doctorMap.put(charge.getChargePK().getDoctorId(), charge.getCharge());
                }
            }
        }
        return doctorMap;
    }

}
