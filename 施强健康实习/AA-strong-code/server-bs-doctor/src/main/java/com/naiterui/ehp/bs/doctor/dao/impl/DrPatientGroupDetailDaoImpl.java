/**
* 
*/
package com.naiterui.ehp.bs.doctor.dao.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.naiterui.common.repository.hibernate.CompatibleBaseDaoImpl;
import com.naiterui.ehp.bp.domain.DrPatientGroupDetail;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.IDrPatientGroupDetailDao;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigInteger;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生患者分组详情
 * @author guoyongxiang
 * @since 2.7.0
 */
@Repository
public class DrPatientGroupDetailDaoImpl extends CompatibleBaseDaoImpl<DrPatientGroupDetail, Long> implements IDrPatientGroupDetailDao {
    @Autowired
    private UcUserFacade ucUserFacade;


    @Override
    public List<Long> getPatientIdsByGroupId(Long groupId, Long doctorId) {
        return super.findForAny("select patientId from DrPatientGroupDetail where groupId=? and doctorId=?", groupId, doctorId);
    }

    @Override
    public List<DrPatientGroupDetail> getDetailByGroupIds(List<Long> groupIds, Long doctorId) {
        String groupIdStr = StringUtil.convertCollection(groupIds);
        return super.find("from DrPatientGroupDetail where groupId in (" + groupIdStr + ") and doctorId=?", doctorId);
    }

    @Override
    public List<DrPatientGroupDetail> getDetailByDoctorId(Long doctorId) {
        return super.find("from DrPatientGroupDetail where doctorId=?", doctorId);
    }

    @Override
    public List<DrPatientGroupDetail> getDetailByDoctorId(Long doctorId, List<Long> patientIds) {
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();
        detachedCriteria.add(Restrictions.eq("doctorId", doctorId));
        detachedCriteria.add(Restrictions.in("patientId", patientIds));
        detachedCriteria.addOrder(Order.desc("changedAt"));
        List<DrPatientGroupDetail> patientGroupDetails = super.findByCriteria(detachedCriteria);
        return patientGroupDetails;
    }

    @Override
    public void savePatientsByGroupId(Long groupId, Long doctorId, List<Long> patientIds) {
        String sql = "insert ignore into dr_patient_group_detail(group_id, doctor_id, patient_id, created_at, created_by, changed_at, changed_by, version) values (?, ?, ?, now(), ?, now(), ?, 0) ";
        if (patientIds != null && patientIds.size() > 0) {
            List<Object[]> parameters = patientIds.stream()
                                                  .map(patientId -> new Object[]{ groupId, doctorId, patientId,
                                                          "doctorSystem", "doctorSystem" })
                                                  .collect(Collectors.toList());
            super.batch(sql, parameters);
        }
    }

    @Override
    public void savePatientsByGroupIdUserCenter(Long groupId, Long doctorId, List<Long> patientIds) {
        String sql = "insert ignore into dr_patient_group_detail(group_id, doctor_id, patient_id, uc_doctor_id, uc_patient_id, created_at, created_by, changed_at, changed_by, version) values (?, ?, ?, ?, ?, now(), ?, now(), ?, 0) ";
        if (patientIds != null && patientIds.size() > 0) {
            List<Object[]> parameters = patientIds.stream()
                    .map(patientId -> {
                        BusinessUserIdDTO build = BusinessUserIdDTO.builder().patientId(patientId).doctorId(doctorId).build();
                        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(build);

                        return new Object[]{ groupId, doctorId, patientId,  Optional.ofNullable(ucUserIdVOResult).map(Result::getData).map(UcUserIdVO::getUcDoctorId).orElse(0L)
                                , Optional.ofNullable(ucUserIdVOResult).map(Result::getData).map(UcUserIdVO::getUcPatientId).orElse(0L),
                                "doctorSystem", "doctorSystem" };
                    })
                    .collect(Collectors.toList());
            super.batch(sql, parameters);
        }
    }

    @Override
    public void removePatientsByGroupId(Long groupId, List<Long> patientIds) {
        StringBuilder bd = new StringBuilder();
        bd.append("delete from dr_patient_group_detail where group_id=? ");
        if (patientIds != null && !patientIds.isEmpty()) {
            String patientIdStr = StringUtil.convertCollection(patientIds);
            bd.append("and patient_id in (").append(patientIdStr).append(")");
        }
        super.executeSQL(bd.toString(), groupId);
    }

    @Override
    public void removePatientsByGroupIdUserCenter(Long groupId, List<Long> patientIds) {
        if (CollectionUtils.isNotEmpty(patientIds)) {
            StringBuilder bd = new StringBuilder();
            bd.append("delete from dr_patient_group_detail where group_id=? ");
            if (!patientIds.isEmpty()) {
                String patientIdStr = StringUtil.convertCollection(patientIds);
                bd.append("and uc_patient_id in (").append(patientIdStr).append(")");
            }
            super.executeSQL(bd.toString(), groupId);
        }
    }

    @Override
    public void savePatientByGroupIds(Long doctorId, Long patientId, Set<Long> groupIds) {
        String sql = "insert ignore into dr_patient_group_detail(group_id, doctor_id, patient_id, created_at, created_by, changed_at, changed_by, version) values (?, ?, ?, now(), ?, now(), ?, 0) ";
        if (groupIds != null && groupIds.size() > 0) {
            List<Object[]> parameters = groupIds.stream()
                                                .map(groupId -> new Object[]{ groupId, doctorId, patientId,
                                                        "doctorSystem", "doctorSystem" })
                                                .collect(Collectors.toList());
            super.batch(sql, parameters);
        }
    }

    @Override
    public void savePatientByGroupIdsUserCenter(Long doctorId, Long ucDoctorId, Long patientId, Long ucPatientId, Set<Long> groupIds) {
        String sql = "insert ignore into dr_patient_group_detail(group_id, doctor_id, uc_doctor_id, patient_id, uc_patient_id, created_at, created_by, changed_at, changed_by, version) values (?, ?, ?, ?, ?, now(), ?, now(), ?, 0) ";
        if (groupIds != null && groupIds.size() > 0) {
            List<Object[]> parameters = groupIds.stream()
                    .map(groupId -> new Object[]{ groupId, doctorId, ucDoctorId, patientId, ucPatientId,
                            "doctorSystem", "doctorSystem" })
                    .collect(Collectors.toList());
            super.batch(sql, parameters);
        }
    }

    @Override
    public void removePatientFromGroupIds(Long patientId, Set<Long> groupIds) {
        if (groupIds == null || groupIds.isEmpty()) {
            return;
        }
        StringBuilder bd = new StringBuilder();
        bd.append("delete from dr_patient_group_detail");
        String patientIdStr = StringUtil.convertListToStr(groupIds);
        bd.append(" where group_id in (").append(patientIdStr).append(")");
        bd.append(" and patient_id=?");
        super.executeSQL(bd.toString(), patientId);
    }

    @Override
    public Map<Long, Long> getPatientCountInGroup(Long doctorId) {
        String sql = "SELECT group_id, count(patient_id) from dr_patient_group_detail where doctor_id=? group by group_id";
        List<Object[]> resultList = super.findBySQLQuery(sql, doctorId);
        Map<Long, Long> map = new HashMap<>();
        if (null != resultList) {
            resultList.forEach(objArray -> {
                Long groupId = Long.valueOf(String.valueOf(objArray[0]));
                Long patientCount = Long.valueOf(String.valueOf(objArray[1]));
                map.put(groupId, patientCount);
            });
        }
        return map;
    }

    @Override
    public Map<Long, Long> getPatientCountInGroupUserCenter(Long doctorId) {
        String sql = "SELECT group_id, count(DISTINCT uc_patient_id) from dr_patient_group_detail where doctor_id=? group by group_id";
        List<Object[]> resultList = super.findBySQLQuery(sql, doctorId);
        Map<Long, Long> map = new HashMap<>();
        if (null != resultList) {
            resultList.forEach(objArray -> {
                Long groupId = Long.valueOf(String.valueOf(objArray[0]));
                Long patientCount = Long.valueOf(String.valueOf(objArray[1]));
                map.put(groupId, patientCount);
            });
        }
        return map;
    }


    @Override
    public Map<Long, Long> getPatientCountInGroupByDoctorIdAndPatientIdList(Long doctorId, List<Long> patientIdList) {
        String sql;
        Map<Long, Long> map = new HashMap<>();
        if (CollUtil.isNotEmpty(patientIdList)) {
            sql = "SELECT group_id, count(DISTINCT patient_id) from dr_patient_group_detail where doctor_id=? and patient_id in("
                    + StringUtil.convertListToStr(patientIdList) + ") group by group_id";
            List<Object[]> resultList = super.findBySQLQuery(sql, doctorId);
            if (null != resultList) {
                resultList.forEach(objArray -> {
                    Long groupId = Long.valueOf(String.valueOf(objArray[0]));
                    Long patientCount = Long.valueOf(String.valueOf(objArray[1]));
                    map.put(groupId, patientCount);
                });
            }
        }
        return map;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, List<DrPatientGroupDetail>> getPatientUserGroupVoByDoctorId(Long doctorId) {
        String sql = "SELECT group_id, patient_id, created_at  from dr_patient_group_detail where doctor_id = ? order by created_at desc";
        List<Object[]> resultList = super.findBySQLQuery(sql, doctorId);
        Map<Long, List<DrPatientGroupDetail>> groupIdMap = new HashMap<>();
        if (null != resultList) {
            resultList.forEach(objArray -> {
                Long groupId = Long.valueOf(String.valueOf(objArray[0]));
                Long patientId = Long.valueOf(String.valueOf(objArray[1]));
                Date createAt = DateUtil.parseDateTime(String.valueOf(objArray[2]));
                List<DrPatientGroupDetail> patientIdList = Optional.ofNullable(groupIdMap.get(groupId))
                        .orElse(new ArrayList<>());
                DrPatientGroupDetail drPatientGroupDetail = new DrPatientGroupDetail();
                drPatientGroupDetail.setGroupId(groupId);
                drPatientGroupDetail.setPatientId(patientId);
                drPatientGroupDetail.setCreatedAt(createAt);
                patientIdList.add(drPatientGroupDetail);
                groupIdMap.put(groupId, patientIdList);
            });
        }
        return groupIdMap;
    }

    @Override
    public List<Long> getPatientIdsByGroupIds(List<Long> groupIds) {
        String sql = "select patient_id from dr_patient_group_detail where group_id in (" + StringUtil.convertListToStr(groupIds) + ")";
        List<BigInteger> list = super.findBySQLQuery(sql);
        List<Long> result = new ArrayList<>();
        if (list != null && list.size() > 0) {
            result = list.stream().filter(Objects::nonNull).map(BigInteger::longValue).collect(Collectors.toList());
        }
        return result;
    }

    @Override
    public void removeDoctorPatien(Long doctorId, Long patientId) {
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();
        detachedCriteria.add(Restrictions.eq("doctorId", doctorId));
        detachedCriteria.add(Restrictions.eq("patientId", patientId));
        List<DrPatientGroupDetail> patientGroupDetails = super.findByCriteria(detachedCriteria);
        patientGroupDetails.forEach(super::remove);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DrPatientGroupDetail> getPatientIdsPageByGroupId(Long groupId, Long doctorId) {
        String sql;
        if (Objects.nonNull(groupId)) {
            sql = "SELECT ppd.patient_id, dpgd.created_at " +
                    " FROM " +
                    " patient_personal_doctor ppd " +
                    " LEFT JOIN dr_patient_group_detail dpgd ON ( ppd.doctor_id = dpgd.doctor_id AND ppd.patient_id = dpgd.patient_id )  " +
                    " WHERE " +
                    " ppd.relation_flag = 0 " +
                    " AND ppd.doctor_id = ? AND dpgd.group_id = " + groupId;
        } else {
            sql = "SELECT ppd.patient_id, dpgd.created_at " +
                    " FROM " +
                    " patient_personal_doctor ppd " +
                    " LEFT JOIN dr_patient_group_detail dpgd ON ( ppd.doctor_id = dpgd.doctor_id AND ppd.patient_id = dpgd.patient_id )  " +
                    " WHERE " +
                    " ppd.relation_flag = 0 " +
                    " AND ppd.doctor_id = ? AND dpgd.group_id is null ";
        }
        sql = sql + " ORDER BY dpgd.created_at";
        List<Object[]> resultList = super.findBySQLQuery(sql, doctorId);
        List<DrPatientGroupDetail> patientIdList = new ArrayList<>();
        if (null != resultList) {
            resultList.forEach(objArray -> {
                DrPatientGroupDetail drPatientGroupDetail = new DrPatientGroupDetail();
                Long patientId = Long.valueOf(String.valueOf(objArray[0]));
                Date createAt = DateUtil.parseDateTime(String.valueOf(objArray[1]));
                drPatientGroupDetail.setPatientId(patientId);
                drPatientGroupDetail.setCreatedAt(createAt);
                patientIdList.add(drPatientGroupDetail);
            });
        }
        return patientIdList;
    }

}
