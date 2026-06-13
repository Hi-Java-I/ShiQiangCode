/**
 *
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.google.common.collect.Lists;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.domain.DrMessageConsultCharge;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.IDrMessageConsultChargeDao;
import com.naiterui.ehp.bs.doctor.vo.PatientMessageChargeVO;
import com.naiterui.ehp.bs.doctor.vo.RevisitFlagVO;

/**
 * 医生图文咨询收费持久层
 *
 * @author guoyongxiang
 * @since 2.7.0
 */
@Repository
public class DrMessageConsultChargeDaoImpl extends DefaultBaseDaoImpl<DrMessageConsultCharge, Long> implements IDrMessageConsultChargeDao {

    @Override
    public Integer getChargeById(Long doctorId, Long patientId) {
        DrMessageConsultCharge drMessageConsultCharge = this.findOne("from DrMessageConsultCharge where chargePK.doctorId=? and chargePK" +
                ".patientId=?", doctorId, patientId);
        if (drMessageConsultCharge != null) {
            return drMessageConsultCharge.getCharge();
        }
        drMessageConsultCharge = this.findOne("from DrMessageConsultCharge where chargePK.doctorId=? and chargePK" +
                ".patientId=?", doctorId, 0L);
        if (drMessageConsultCharge != null) {
            return drMessageConsultCharge.getCharge();
        }
        return 0;
    }


    /**
     * 根据医生id和患者列表获取收费金额列表(
     * DrMessageConsultChargeDaoImpl.getChargeListByDoctorId()
     *
     * @param doctorId
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年4月11日
     * @since 2.7.0
     */
    @Override
    public Map<Long, Integer> getChargeListByDoctorId(Long doctorId) {
        String hql = "from DrMessageConsultCharge where chargePK.doctorId=? ";

        List<DrMessageConsultCharge> chargeList = this.find(hql, doctorId);

        Map<Long, Integer> patientMap = Optional.ofNullable(chargeList).orElse(Lists.newArrayList()).stream()
                                                .collect(Collectors.toMap(charge -> charge.getChargePK().getPatientId(),
                                                        DrMessageConsultCharge::getCharge, (a, b) -> b));
        return patientMap;
    }

    /**
     * 极限测试：
     * 本地48000条数据SSD硬盘MacPro插入约11秒，查询300毫秒，可将saveOrUpdate优化为区分开insert与update，将update使用一条语句批量更新，将节约大量时间，测试时一条update
     * 语句更新48000条数据大约耗时300毫秒。
     * 由于目前实际业务量场景，为避免使业务变复杂，暂不考虑极限情况，以上方案供后续优化参考使用。
     *
     * @param doctorId
     * @param changeVOList
     *
     * @Author guoyongxiang
     * @Date 2017年3月31日
     * @see IDrMessageConsultChargeDao#saveChargeByDoctorId(java.lang.Long, * java
     * .util.Set)
     * @since 2.7.0
     */
    @Override
    public void saveChargeByDoctorId(Long doctorId, Set<PatientMessageChargeVO> changeVOList) {
        String sql = "insert into dr_message_consult_charge(doctor_id, patient_id, charge, created_at, created_by, " +
                "changed_at, changed_by, version) values (?, ?, ?, now(), ?, now(), ?, version+1) ON DUPLICATE KEY " +
                "UPDATE charge=?, changed_at=now(), changed_by=?, version=version+1 ";
        if (changeVOList != null && changeVOList.size() > 0) {
            List<Object[]> parameters = changeVOList.stream()
                                                    .map(vo -> new Object[]{ doctorId, vo.getPatientId(), vo
                                                            .getCharge(), "doctorSystem", "doctorSystem", vo
                                                            .getCharge(), "doctorSystem" })
                                                    .collect(Collectors.toList());
            super.batch(sql, parameters);
        }
    }

    @Override
    public void deleteChareByDoctorId(Long doctorId) {
        String sql = "delete from dr_message_consult_charge where doctor_id=?";
        super.executeSQL(sql, doctorId);
    }

    @Override
    public void deleteChareByDoctorId(Long doctorId, Set<Long> patientIds) {
        String patientIdStr = StringUtil.convertCollection(patientIds);
        StringBuilder bd = new StringBuilder();
        bd.append("delete from dr_message_consult_charge where doctor_id=? ");

        if (patientIds != null && !patientIds.isEmpty()) {
            bd.append(" and patient_id in(")
              .append(patientIdStr)
              .append(")");
        }
        super.executeSQL(bd.toString(), doctorId);
    }

    /**
     * 根据患者id及医生id列表查询该患者对应医生的诊金
     *
     * @param doctorIds 医生id
     * @param patientId 患者id
     * @return
     */
    @Override
    public Map<Long, Integer> getChargeListByPatientId(List<Long> doctorIds, Long patientId) {
        String doctorIdStr = StringUtil.convertCollection(doctorIds);
        List<DrMessageConsultCharge> chargeList = this
                .find("from DrMessageConsultCharge where chargePK.patientId=? and chargePK.doctorId in(" + doctorIdStr + ")", patientId);
        Map<Long, Integer> doctorMap = Optional.ofNullable(chargeList).orElse(Lists.newArrayList()).stream()
                                               .collect(Collectors.toMap(charge -> charge.getChargePK()
                                                                                         .getDoctorId(),
                                                       DrMessageConsultCharge::getCharge, (a, b) -> b));
        return doctorMap;
    }

    /**
     * 获取医生诊费信息
     *
     * @param doctorIds 医生 id (老的 id,注意不是用户中心 id)
     * @param patientId 患者 id (注意是用户中心 id)
     * @return 医生诊费信息
     * @author liuqiuyi
     * @date 2022/3/29 11:13
     */
    @Override
    public List<DrMessageConsultCharge> getChargeByPatientIds(Set<Long> doctorIds, Long patientId) {
        String doctorIdStr = StringUtil.convertCollection(doctorIds);
        if (Objects.isNull(patientId)) {
            patientId = 0L;
        }
        return this.find("from DrMessageConsultCharge where uc_patient_id=? and chargePK.doctorId in(" + doctorIdStr + ")", patientId);
    }

    @Override
    public List<RevisitFlagVO> findRevisitFlag(Date dateGte, Date dateLt) {
        List<RevisitFlagVO> revisitFlagList = new ArrayList<>();
        if (dateGte == null || dateLt == null) {
            return revisitFlagList;
        }

        String sql = "SELECT r.doctor_id,r.patient_id,r.session_id,oi.recom_id FROM e_order_item oi " +
                "INNER JOIN dr_medication_recom r ON oi.recom_id = r.id " +
                "INNER JOIN e_order o ON oi.order_id = o.id " +
                "WHERE o.pay_status != 0 AND oi.changed_at BETWEEN ? AND ?";
        List<Object[]> result = super.findBySQLQuery(sql, dateGte, dateLt);
        if (result != null) {
            for (Object[] objArray : result) {
                Long doctorId = Long.valueOf(String.valueOf(objArray[0]));
                Long patientId = Long.valueOf(String.valueOf(objArray[1]));
                Long sessionId = Long.valueOf(Optional.ofNullable(String.valueOf(objArray[2])).orElse("0"));
                Long recomId = Long.valueOf(String.valueOf(objArray[3]));
                revisitFlagList.add(RevisitFlagVO
                        .builder()
                        .doctorId(doctorId)
                        .patientId(patientId)
                        .recomId(recomId)
                        .sessionId(sessionId)
                        .build());
            }
        }
        return revisitFlagList;
    }
}
