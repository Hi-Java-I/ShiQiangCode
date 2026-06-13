/**
* 
*/
package com.naiterui.ehp.bs.doctor.dao.impl;

import com.naiterui.common.repository.hibernate.CompatibleBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bp.bo.doctor.AuthorizeAssistentBO;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Login;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.IDoctorDao;
import com.naiterui.ehp.bs.doctor.dto.DoctorInfoDTO;
import com.naiterui.ehp.bs.doctor.dto.DoctorReserveDTO;
import com.naiterui.ehp.bs.doctor.vo.DoctorCityVO;
import com.naiterui.ehp.bs.doctor.vo.EasemobDoctorVO;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @Description 概述
 */
@Repository
public class DoctorDaoImpl extends CompatibleBaseDaoImpl<Doctor, Long> implements IDoctorDao {

    @Override
    public Doctor getDoctorById(Long doctorId) {
        List<Doctor> list = super.find("from Doctor where id=?", doctorId);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    @Override
    public Doctor getDoctorByPhone(String phone) {
        List<Doctor> list = super.find("from Doctor where phone=?", phone);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    @Override
    public Doctor getDoctorByUserId(Long doctorId) {
        List<Doctor> list = super.find("from Doctor where userId=?", doctorId);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    @Override
    public Page<Doctor> findUnLoginByTime(Date start, Date end, int pageNo, int pageSize) {
        String hql = "from Login where lastLoginTime is null and createdAt >= ? and createdAt <=? ";
        Page<Login> page = super.pagedQueryForAny(hql, pageNo, pageSize, new Object[] { start, end });
        Set<Long> doctorIdSet = new HashSet<>();
        for (Login login : page.getResult()) {
            doctorIdSet.add(login.getId());
        }
        StringBuilder buf = new StringBuilder();
        if (!doctorIdSet.isEmpty()) {
            for (Long aDoctorIdSet : doctorIdSet) {
                buf.append(aDoctorIdSet).append(",");
            }
        }
        List<Doctor> list = new ArrayList<>();
        if (buf.length() > 0) {
            buf.deleteCharAt(buf.lastIndexOf(","));
            String hqlDr = "from Doctor where userId in (" + buf.toString() + ")";
            list = super.find(hqlDr);
        }
        Page<Doctor> result = new Page<>();
        result.setPageNo(page.getPageNo());
        result.setPageSize(page.getPageSize());
        result.setResult(list);
        result.setTotalCount(page.getTotalCount());
        return result;
    }

    /*
     * 获取医生map(id,实体)
     * IDoctorDao.getDoctorMap()
     */
    @Override
    public Map<Long, Doctor> getDoctorMap(Set<Long> doctorIds) {
        Map<Long, Doctor> resultMap = new HashMap<>();
        List<Doctor> doctorList = this.getDoctors(doctorIds);
        if (null != doctorList && !doctorList.isEmpty()) {
            for (Doctor doctor : doctorList) {
                resultMap.put(doctor.getId(), doctor);
            }
        }
        return resultMap;
    }

    @Override
    public List<Doctor> getDoctors(Set<Long> doctorIds) {
        List<Doctor> doctorList = new ArrayList<>();
        if (null != doctorIds && !doctorIds.isEmpty()) {
            String doctorIdStr = doctorIds.toString();
            doctorIdStr = doctorIdStr.substring(1, doctorIdStr.length() - 1);
            doctorList = super.find(" FROM Doctor WHERE id IN (" + doctorIdStr + ")");
        }
        return doctorList;
    }

    @Override
    public List<Doctor> getDoctorInfoByName(String name) {
        String sql = "FROM Doctor WHERE auth_data_status = 2 AND record_status = 2 AND name like %" + name + "% limit 10";
        return super.find(sql);
    }

    /**
     * 获取环信医生资料信息
     * 兼容CMS旧接口使用，环信功能客户端强更后删除
     * DoctorDaoImpl.getEasemobDoctorInfo()
     * @Author guoyongxiang
     * @Date 2017年2月16日
     * @since 1.0.0
     * @return
     */
    @Override
    @Deprecated
    public EasemobDoctorVO getEasemobDoctorInfo(String phone) {
        StringBuilder bd = new StringBuilder();
        bd.append(" select dr.id,dr.name,dr.gender,dr.phone,dr.title_id titleId");
        bd.append(" ,if(dr.department_id=0,dr.custom_department,dpt.name) departmentName");
        bd.append(" ,if(dr.hospital_id=0,dr.hospital_name,hpt.name) hospitalName");
        bd.append(" ,if(dr.hospital_id=0,CONCAT(ct.parent_name, ',' , ct.name) , (select CONCAT(parent_name, ',' , name) from cms_city where id=hpt.city_id)) cityName");

        bd.append(" ,l.inviter_type parentType");
        bd.append(" ,pb.real_name businessName");
        bd.append(" ,pb.phone_num businessPhone");
        bd.append(" ,cbp.name partnerName");

        bd.append(" from (select * from doctor where phone=?) dr");
        bd.append(" left join dr_department dpt on dr.department_id=dpt.id");
        bd.append(" left join dr_hospital hpt on dr.hospital_id=hpt.id");
        bd.append(" left join cms_city ct on dr.city_id=ct.id");
        bd.append(" left join dr_invter_log l on dr.id=l.invitee_id and l.inviter_type=0");
        bd.append(" left join dr_business_deputy pb on l.inviter_type=0 and pb.id=l.inviter_id");
        bd.append(" left join cms_bs_partner cbp on pb.partner_id=cbp.id");

        List<EasemobDoctorVO> doctorList = super.sqlQuery2Bean(EasemobDoctorVO.class, bd.toString(), phone);
        if (doctorList != null && !doctorList.isEmpty()) {
            return doctorList.get(0);
        }
        return null;
    }

    /**
     * 环信获取客户信息
     * DoctorDaoImpl.getEasemobDoctorInfo()
     * @Author guoyongxiang
     * @Date 2017年2月20日
     * @since 1.0.0
     * @param doctorId
     * @return
     */
    @Override
    public EasemobDoctorVO getEasemobDoctorInfoById(Long doctorId) {
        StringBuilder bd = new StringBuilder();
        bd.append(" select dr.id,dr.name,dr.gender,dr.phone,dr.title_id titleId");
        bd.append(" ,if(dr.department_id=0,dr.custom_department,dpt.name) departmentName");
        bd.append(" ,if(dr.hospital_id=0,dr.hospital_name,hpt.name) hospitalName");
        bd.append(" ,if(dr.hospital_id=0,CONCAT(ct.parent_name, ',' , ct.name) , (select CONCAT(parent_name, ',' , name) from cms_city where id=hpt.city_id)) cityName");

        bd.append(" ,l.inviter_type parentType");
        bd.append(" ,pb.real_name businessName");
        bd.append(" ,pb.phone_num businessPhone");
        bd.append(" ,cbp.name partnerName");

        bd.append(" from (select * from doctor where id=?) dr");
        bd.append(" left join dr_department dpt on dr.department_id=dpt.id");
        bd.append(" left join dr_hospital hpt on dr.hospital_id=hpt.id");
        bd.append(" left join cms_city ct on dr.city_id=ct.id");
        bd.append(" left join dr_invter_log l on dr.id=l.invitee_id and l.inviter_type=0");
        bd.append(" left join dr_business_deputy pb on l.inviter_type=0 and pb.id=l.inviter_id");
        bd.append(" left join cms_bs_partner cbp on pb.partner_id=cbp.id");

        List<EasemobDoctorVO> doctorList = super.sqlQuery2Bean(EasemobDoctorVO.class, bd.toString(), doctorId);
        if (doctorList != null && !doctorList.isEmpty()) {
            return doctorList.get(0);
        }
        return null;
    }

    @Override
    public List<BigInteger> getDoctorListForLabelType(Integer type) {
        String sql = "select id from doctor where label_type & " + type + "=" + type;
        List<BigInteger> idList = (List<BigInteger>) super.getSQLQuery(sql).list();
        return idList;
    }

    @Override
    public List<DoctorCityVO> getDoctorCity(Set<Long> ids) {
        String drIdStr = StringUtil.convertCollection(ids);
        StringBuilder sql = new StringBuilder();
        sql.append("select dr.id  doctorId,dr.hospital_id hospitalId,dr.city_id  customCityId,ho.city_id  cityId ");
        sql.append("from doctor dr  LEFT JOIN dr_hospital ho on dr.hospital_id=ho.id  ");
        sql.append("where  dr.id in(" + drIdStr + ")  ");
        List<DoctorCityVO> result = super.sqlQuery2Bean(DoctorCityVO.class, sql.toString());
        return result;

    }

    @Override
    public List<Doctor> getPersonalDoctors(Long ucPatientId, int accountStatus) {
        List<Doctor> result = new ArrayList<>();

        // 私人医生
        String hpSql = "select doctor_id from patient_personal_doctor where uc_patient_id = ? ";
        List drIds = super.findBySQLQuery(hpSql, ucPatientId);
        // 没有私人医生
        if (drIds.isEmpty()) {
            return result;
        }

        String hql = "from Doctor where id in (" + drIds.toString().replace("[", "").replace("]", "") + ")";

        // 状态值为-1，取全部状态数据，否则按状态取
        if (accountStatus != -1) {
            // 加状态过滤
            hql += " and accountStatus = " + accountStatus;
        }
        result = super.find(hql);
        return result;
    }

    @Override
    public Map<Long, Integer> getDrSpecialCity(String drIds) {
        Map<Long, Integer> result = new HashMap<>();
        String sql = "select dc.doctor_id,dc.city_id from dr_city dc where dc.doctor_id in (" + drIds + ")";
        List<Object[]> drCityInfo = super.findBySQLQuery(sql);
        if (null != drCityInfo && drCityInfo.size() > 0) {
            for (Object[] obj : drCityInfo) {
                Long doctorId = ((BigInteger) obj[0]).longValue();
                Integer cityId = (Integer) obj[1];
                result.put(doctorId, cityId);
            }
        }
        return result;
    }

    @Override
    public List<DoctorReserveDTO> getDoctorByIds(Set<Long> ids) {
        String drIdStr = StringUtil.convertCollection(ids);
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT d.id,d.name,d.head_url,d.expertise,dep.name as department,d.custom_department,")
                .append(" d.title_id,h.name as hospital,d.hospital_name FROM doctor d ").append(" LEFT JOIN dr_hospital h ON d.hospital_id = h.id ")
                .append(" LEFT JOIN dr_department dep ON dep.id = d.department_id ").append(" WHERE d.id IN (").append(drIdStr).append(")");

        List<Object[]> list = super.findBySQLQuery(sql.toString());
        List<DoctorReserveDTO> result = new ArrayList<>();
        if (list != null && list.size() > 0) {
            DoctorReserveDTO dto = null;
            for (Object[] objs : list) {
                dto = new DoctorReserveDTO();
                dto.setId(((BigInteger) objs[0]).longValue());
                dto.setName(objs[1] == null ? "" : objs[1].toString());
                dto.setPhoto(objs[2] == null ? "" : objs[2].toString());
                dto.setExpertise(objs[3] == null ? "" : objs[3].toString());

                dto.setDepartment(objs[4] == null ? "" : objs[4].toString());
                dto.setDepartmentCust(objs[5] == null ? "" : objs[5].toString());

                dto.setTitleId(objs[6] == null ? null : (Integer) objs[6]);
                dto.setHospital(objs[7] == null ? "" : objs[7].toString());
                dto.setHospitalCust(objs[8] == null ? "" : objs[8].toString());
                result.add(dto);
            }
        }
        return result;

    }

    @Override
    public List<DoctorInfoDTO> getDoctorInfoByIds(Set<Long> doctorIds) {
        String drIdStr = StringUtil.convertCollection(doctorIds);
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT d.name,d.head_url as headUrl,d.status,dep.name as department,d.custom_department as departmentCust,")
                .append(" d.title_id as titleId,h.name as hospital,d.hospital_name as hospitalCust,d.id as doctorId FROM doctor d ")
                .append(" LEFT JOIN dr_hospital h ON d.hospital_id = h.id ").append(" LEFT JOIN dr_department dep ON dep.id = d.department_id ")
                .append(" WHERE d.id IN (").append(drIdStr).append(")");

        List<DoctorInfoDTO> result = super.sqlQuery(DoctorInfoDTO.class, sql.toString());
        return result;
    }

    @Override
    public void updateDoctorRecordStatus(Long doctorId, Integer recordStatus, String operator) {
        String sql = "UPDATE doctor SET record_status =?,changed_at=NOW(),changed_by=? WHERE id =?";
        super.executeSQLResult(sql,recordStatus,operator,doctorId);
    }
    
    @Override
    public void updateDoctorAuthorizeAssistent(AuthorizeAssistentBO authorizeAssistentBO) {
        int authInteger = authorizeAssistentBO.getIsAuthorize() ? 1 : 0;
        StringBuilder sql = new StringBuilder();
        sql.append("UPDATE doctor SET authorize_status =? WHERE id =? ");
        super.executeSQLResult(sql.toString(),authInteger,authorizeAssistentBO.getDoctorId());
    }

    @Override
    public Doctor getDoctorByUcId(Long doctorUcId) {
        List<Doctor> list = super.find("from Doctor where uc_user_id=?", doctorUcId);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    @Override
    public List<Doctor> getDoctorByUcIds(List<Long> ucDoctorIds) {
        if (CollectionUtils.isEmpty(ucDoctorIds)) {
            return new ArrayList<>();
        }
        String ucDrIds = StringUtil.convertListToStr(ucDoctorIds);
        return super.find("from Doctor where uc_user_id in (" + ucDrIds + ")");
    }
}
