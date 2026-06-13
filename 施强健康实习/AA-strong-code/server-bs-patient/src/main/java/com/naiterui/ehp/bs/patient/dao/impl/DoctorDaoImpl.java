package com.naiterui.ehp.bs.patient.dao.impl;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.DrBayConsult;
import com.naiterui.ehp.bp.domain.DrConsult;
import com.naiterui.ehp.bp.domain.Hospital;
import com.naiterui.ehp.bp.domain.PatientPersonDoctor;
import com.naiterui.common.repository.hibernate.CompatibleBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.patient.dao.IDoctorDao;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.vo.doctor.DoctorVO;

/**
 * 医生信息持久化实现
 * @see IDoctorDao、DefaultBaseDaoImpl

 * @version 2015年6月21日 上午11:56:55 by Amber
 */
@Repository
public class DoctorDaoImpl extends CompatibleBaseDaoImpl<Doctor,Long> implements IDoctorDao {

    /**
     * 根据患者id查询患者的所有私人医生列表ids
     * @Author linhf
     * @Date 2016年4月14日
     * @since 1.0.0
     * @param patientId
     * @param accountStatus 账户状态0:正常，1:禁用
     * @return
     */
    @Override
    public Map<String, Object> getMyPrivateDoctor(Long patientId, int page, int num, Integer accountStatus) {
        Map<String, Object> map = new HashMap<>();
        String hqls = "select d.id,d.name,d.status,d.head_url,d.department_id,d.custom_department,d.title_id,d.account_status "
                + "from doctor d,patient_personal_doctor p " + " where p.relation_flag =0 and d.id=p.doctor_id and p.patient_id= " + patientId
                + (null != accountStatus ? " and d.account_status= " + accountStatus : "");
        Long totalCount = super.getSqlCount(hqls);
        // 如果page和num都大于0时说明需要分页查询，否则查询全部记录
        if (page > 0 && num > 0) {
            hqls += " limit " + (page - 1) * num + "," + num;
        }
        List<Object[]> list = super.findBySQLQuery(hqls); // 医生列表

        map.put("totalCount", totalCount);
        map.put("list", list);

        return map;
    }

    @Override
    public Page<DoctorVO> getMyDoctors(Long patientId, int page, int num) {
        String sql = "select d.id as doctorId, " +
                "d.name as name, " +
                "d.head_url as photo, " +
                "d.title_id as titleId, " +
                "d.expertise as expertise, " +
                "d.hospital_id as hospitalId, " +
                "d.hospital_name as hospital, " +
                "d.department_id as departmentId, " +
                "d.status as authStatus, " +
                "d.custom_department as department " +
                "from doctor d, patient_personal_doctor r where r.relation_flag = 0 and r.patient_id = ? and d.id=r.doctor_id and d.account_status = 0 order by r.create_at asc";
        return super.pagedSqlQuery(DoctorVO.class, sql, page, num, patientId);
    }



    @Override
    public Page<DoctorVO> getMyDoctorsByUserCenter(Long patientUserId, int page, int num) {
        String sql = "select DISTINCT d.id as doctorId, " +
                "d.name as name, " +
                "d.register_flag as registerFlag, " +
                "d.head_url as photo, " +
                "d.title_id as titleId, " +
                "d.expertise as expertise, " +
                "d.hospital_id as hospitalId, " +
                "d.hospital_name as hospital, " +
                "d.department_id as departmentId, " +
                "d.status as authStatus, " +
                "d.custom_department as department, " +
                "dr.agency_id as agencyId, " +
                "d.uc_user_id as doctorUserId " +
                "from doctor d, patient_personal_doctor r, dr_record_relation dr  where r.relation_flag = 0 and r.uc_patient_id = ? and d.id=r.doctor_id and d.account_status = 0  and d.id=dr.doctor_id order by r.create_at asc";
        return super.pagedSqlQuery(DoctorVO.class, sql, page, num, patientUserId);
    }

    @Override
    public Doctor getDoctorUserCenter(Long doctorUserId){
        /*String sql = "from doctor where uc_user_id = ?";
        List<Doctor> doctors = super.find(sql, doctorUserId);
        if (CollectionUtils.isNotEmpty(doctors)){
            return doctors.get(0);
        }
        return null;*/
        String sql = "select id, name, department_id, hospital_id,custom_department,hospital_name,authorize_status,uc_user_id,status,head_url,account_status from doctor where uc_user_id = ?";
        List<Doctor> doctors = super.sqlQuery(Doctor.class, sql, doctorUserId);
        if (CollectionUtils.isNotEmpty(doctors)){
            return doctors.get(0);
        }
        return null;
    }


    @Override
    public int getFansNum(Long doctorId) {
        // 查询关注人数
        String fans = "select count(patient_id) from attend where doctor_id = ?";
        List fansResult = super.findBySQLQuery(fans, doctorId);

        int fansNum = 0;

        if (fansResult.size() > 0) {
            fansNum = ((BigInteger) fansResult.get(0)).intValue();
        }

        // 查询绑定人数
        String personal = "select count(patient_id) from patient_personal_doctor where doctor_id = ?";
        List personalResult = super.findBySQLQuery(personal, doctorId);

        int personalNum = 0;

        if (personalResult.size() > 0) {
            personalNum = ((BigInteger) personalResult.get(0)).intValue();
        }
        return personalNum + fansNum;
    }

    @Override
    public Page<Object[]> findDoctors(String keyword, Integer departmentId, Integer cityId, int page, int num) {

        // 拼接in查询条件
        StringBuilder citys = null; // 关键字，城市名匹配 or
        StringBuilder hospitals = null; // 关键字，医院名匹配 or
        StringBuilder departments = null; // 科室过滤 and
        StringBuilder citySelect = null; // 城市过滤 and

        String hql = "select d.id,d.name,d.head_url,d.title_id,d.department_id,d.hospital_id,d.hospital_name,d.expertise,praise.num,d.status,d.custom_department from (select * from doctor where account_status = 0 and status = 1 and type=0";// 已认证且未被禁用的用户,非测试医生（type＝0为普通医生，1为测试医生）

        // and 拼接一级科室过滤
        if (departmentId != null && departmentId > 0) {
            String depSql = "select id from dr_department where id= ? or parent_id = ?";// 当前科室以及所有子科室
            List departs = super.findBySQLQuery(depSql, departmentId, departmentId);
            if (departs.size() > 0) {
                departments = new StringBuilder("(");
                for (Iterator iter = departs.iterator(); iter.hasNext();) {
                    departments.append(iter.next());
                    if (iter.hasNext()) {
                        departments.append(",");
                    }
                }
                departments.append(")");
            }
        }
        if (departments != null) {
            hql += " and department_id in" + departments;
        }

        // and 拼接城市过滤
        if (cityId != null && cityId > 0) {
            String csql = "select id from cms_city where id = ? or parent_id = ?"; // 当前城市以及所有子城市
            List cids = super.findBySQLQuery(csql, cityId, cityId);
            if (cids.size() > 0) {
                citySelect = new StringBuilder("(");
                for (Iterator iter = cids.iterator(); iter.hasNext();) {
                    citySelect.append(iter.next());
                    if (iter.hasNext()) {
                        citySelect.append(",");
                    }
                }
                citySelect.append(")");
            }
        }
        if (citySelect != null) {
            hql += " and city_id in" + citySelect;
        }

        // and 拼接关键字

        if (StringUtils.isNotEmpty(keyword)) {

            // 关键字 or 匹配城市
            String citySql = "select id from cms_city where name like ?";
            List cids = super.findBySQLQuery(citySql, "%" + keyword + "%");

            if (cids.size() > 0) {

                citys = new StringBuilder("(");
                for (Iterator iter = cids.iterator(); iter.hasNext();) {
                    citys.append(iter.next());
                    if (iter.hasNext()) {
                        citys.append(",");
                    }
                }
                citys.append(")");

            }

            // 关键字 or 匹配医院
            String hpSql = "select id from dr_hospital where name like ?";
            List hpIds = super.findBySQLQuery(hpSql, "%" + keyword + "%");

            if (hpIds.size() > 0) {
                hospitals = new StringBuilder("(");
                for (Iterator iter = hpIds.iterator(); iter.hasNext();) {
                    hospitals.append(iter.next());
                    if (iter.hasNext()) {
                        hospitals.append(",");
                    }
                }
                hospitals.append(")");
            }
        }

        if (citys == null && hospitals == null) {
            hql += " and (name like ? or hospital_name like ?)";
        } else {
            hql += " and ( name like ? or hospital_name like ?";
            if (citys != null) {
                hql += " or city_id in " + citys;
            }
            if (hospitals != null) {
                hql += " or hospital_id in " + hospitals;
            }
            hql += ")";
        }

        hql += ") d left join (select  count(id) as num,doctor_id as did from dr_comment where result=1 group by doctor_id) praise on praise.did=d.id  order by praise.num desc;";
        // Page<Doctor> result = super.pagedQuery(hql, page, num, "%" + keyword
        // + "%");
        List<Object[]> results = super.findBySQLQuery(hql, "%" + keyword + "%", "%" + keyword + "%");
        Page<Object[]> pageResult = new Page<>();
        pageResult.setPageNo(page);
        pageResult.setPageSize(num);
        int totalCount = results.size();
        pageResult.setTotalCount(totalCount);
        if (results.size() > 0) {
            int start = Page.getStartOfPage(page, num);
            int end = start + num;
            if (start > results.size()) {
                // 页码信息有误，返回首页数据
                start = 0;
                end = start + num;
            }
            pageResult.setResult(results.subList(start, end > results.size() ? results.size() : end));
        }
        return pageResult;
    }

    @Override
    public String getHospitalName(Integer hospitalId) {
        String hql = "from Hospital where id = ?";
        List<Hospital> result = super.findForAny(hql, new Object[] { hospitalId });
        return result.size() > 0 ? result.get(0).getName() : "";
    }

    @Override
    public List<DrConsult> getDoctorConsults(Long doctorId) {
        String hql = "from DrConsult where doctorId = ? order by weekIndex";
        return super.findForAny(hql, new Object[] { doctorId });
    }

    @Override
    public List<DrBayConsult> getDoctorBayConsults(Long doctorId) {
        String hql = "from DrBayConsult where doctorId = ? order by weekIndex";
        return super.findForAny(hql, new Object[] { doctorId });
    }

    @Override
    // 无用方法
    public List<Doctor> getPersonalDoctors(Long patientId, int accountStatus) {
        List<Doctor> result = new ArrayList<>();

        // 私人医生
        String hpSql = "select doctor_id from patient_personal_doctor where patient_id = ? ";
        List drIds = super.findBySQLQuery(hpSql, patientId);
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
    public Hospital getDoctorHospital(Integer hospitalId) {
        String hql = "from Hospital where id = ?";
        List<Hospital> hospitals = super.findForAny(hql, new Object[] { hospitalId });
        return hospitals.size() > 0 ? hospitals.get(0) : null;
    }

    @Override
    // 未涉及敏感信息不做修改
    public Doctor getNewPersonalDoctor(Long patientId) {
        String pdHql = "from PatientPersonDoctor where personPK.patientId=? order by createAt desc";
        List<PatientPersonDoctor> personalDoctors = super.findForAny(pdHql, patientId);
        if (personalDoctors.size() > 0) {
            Long doctorId = personalDoctors.get(0).getPersonPK().getDoctorId();
            String hql = "from Doctor where id = ?";
            List<Doctor> result = super.find(hql, doctorId);
            return (result == null || result.isEmpty()) ? null : result.get(0);
        } else {
            return null;
        }
    }

    @Override
    // 未涉及敏感信息不做修改
    public Map<Long, Doctor> getDoctorInfoByDrIds(Set<Long> doctorIds) {
        Map<Long, Doctor> doctorMap = new HashMap<>();
        // 参数为空直接返回
        if (doctorIds == null || doctorIds.size() == 0) {
            return doctorMap;
        }
        // 拼接医生id
        StringBuilder drIds = new StringBuilder("(");
        for (Iterator<Long> iter = doctorIds.iterator(); iter.hasNext();) {
            // 取next
            Long doctorId = iter.next();
            // 如果当前还有next，拼接","
            drIds.append(doctorId);
            if (iter.hasNext()) {
                drIds.append(",");
            }
        }
        drIds.append(")");

        String hql = "FROM Doctor where id in " + drIds;
        List<Doctor> doctors = this.find(hql);

        // 处理查询结果
        for (Doctor doctor : doctors) {
            doctorMap.put(doctor.getId(), doctor);
        }
        return doctorMap;
    }

    @Override
    public Integer getPatientNum(Long doctorId) {
        // 查询医生下面的患者数
        String sql = "select count(1) from patient_personal_doctor where doctor_id=?";
        List countList = super.findBySQLQuery(sql, doctorId);
        Integer patientNum = countList.size() > 0 ? Integer.parseInt(countList.get(0).toString()) : 0;
        return patientNum;
    }

    @Override
    public Map<String, Integer> getDoctorCommentNum(Long doctorId) {
        // 所有评价数
        String sqlAll = "select count(1) from dr_consult_comment where doctor_id=?";
        List countAllList = super.findBySQLQuery(sqlAll, doctorId);
        Integer countALL = countAllList.size() > 0 ? Integer.parseInt(countAllList.get(0).toString()) : 0;

        // 好评数
        String sqlGood = "select count(1) from dr_consult_comment where doctor_id=? and (star_level=" + PatientConstant.STARS_LEVEL_4
                + " or star_level=" + PatientConstant.STARS_LEVEL_5 + ")";
        List countGoodList = super.findBySQLQuery(sqlGood, doctorId);
        Integer countGood = countGoodList.size() > 0 ? Integer.parseInt(countGoodList.get(0).toString()) : 0;

        Map<String, Integer> commentMap = new HashMap<>();
        commentMap.put("all", countALL);
        commentMap.put("good", countGood);
        return commentMap;
    }

    /**
     * @Author Gaoll
     * @Date 2016年8月12日
     * @since 1.0.0
     * @param doctorIds
     * @return
     */
    @Override
    // 未涉及敏感信息不做修改
    public Map<Long, Doctor> getDoctorMap(Collection<Long> doctorIds) {

        Map<Long, Doctor> resultMap = new HashMap<>();

        String queryStr = StringUtil.convertCollection(doctorIds);
        if (StringUtils.isNotEmpty(queryStr)) {
            String hql = " FROM Doctor WHERE id IN (" + queryStr + ")";
            List<Doctor> doctorList = super.find(hql, new Object[] {});
            if (null != doctorList && !doctorList.isEmpty()) {
                for (Doctor tempDoctor : doctorList) {
                    resultMap.put(tempDoctor.getId(), tempDoctor);
                }
            }
        }
        return resultMap;
    }

    @Override
    public List<Doctor> getDoctorByIds(List<Long> doctorIds) {
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();
        detachedCriteria.add(Restrictions.in("id", doctorIds));
        detachedCriteria.add(Restrictions.eq("accountStatus", 0));
        return super.findByCriteria(detachedCriteria);
    }


    @Override
    public Doctor getDoctorById(Long doctorId) {
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();
        detachedCriteria.add(Restrictions.eq("id", doctorId));
        detachedCriteria.add(Restrictions.eq("accountStatus", 0));
        return super.findByCriteriaUnique(detachedCriteria);
    }

    @Override
    public Map<Long, Integer> getDoctorPatientNumByIds(List<Long> ids) {
        Map<Long, Integer> map = new HashMap<>();
        String queryStr = StringUtil.convertCollection(ids);
        if (StringUtils.isNotEmpty(queryStr)) {
            String sql = "select doctor_id,count(1) from patient_personal_doctor where doctor_id in (" + queryStr + ") group by doctor_id";
            List<Object[]> countList = super.findBySQLQuery(sql);
            if (countList != null && !countList.isEmpty()) {
                for (Object[] column : countList) {
                    Long doctorId = ((BigInteger) column[0]).longValue();
                    Integer count = ((BigInteger) column[1]).intValue();
                    map.put(doctorId, count);
                }
            }
        }
        return map;
    }

    @Override
    public Map<Long, Map<String, Integer>> getDoctorCommentNumByIds(List<Long> ids) {
        Map<Long, Map<String, Integer>> doctorMap = new HashMap<>();
        Map<Long, Integer> allMap = new HashMap<>();
        Map<Long, Integer> goodMap = new HashMap<>();
        String queryStr = StringUtil.convertCollection(ids);
        if (StringUtils.isNotEmpty(queryStr)) {
            // 总评价数
            String allSql = "select doctor_id,count(1) from dr_consult_comment where doctor_id in (" + queryStr + ") group by doctor_id";
            List<Object[]> countList = super.findBySQLQuery(allSql);
            if (countList != null && !countList.isEmpty()) {
                for (Object[] column : countList) {
                    Long doctorId = ((BigInteger) column[0]).longValue();
                    Integer count = ((BigInteger) column[1]).intValue();
                    allMap.put(doctorId, count);
                }
            }
            // 好评数
            String sqlGood = "select doctor_id, count(1) from dr_consult_comment where doctor_id in(" + queryStr + ") and (star_level="
                    + PatientConstant.STARS_LEVEL_4 + " or star_level=" + PatientConstant.STARS_LEVEL_5 + ") group by doctor_id";
            List<Object[]> goodList = super.findBySQLQuery(sqlGood);
            if (goodList != null && !goodList.isEmpty()) {
                for (Object[] column : goodList) {
                    Long doctorId = ((BigInteger) column[0]).longValue();
                    Integer count = ((BigInteger) column[1]).intValue();
                    goodMap.put(doctorId, count);
                }
            }
            // 整合数据
            for (Long id : ids) {
                Map<String, Integer> allGoodMap = new HashMap<>();
                if (allMap.get(id) == null) {
                    allGoodMap.put("all", 0);
                } else {
                    allGoodMap.put("all", allMap.get(id));
                }

                if (goodMap.get(id) == null) {
                    allGoodMap.put("good", 0);
                } else {
                    allGoodMap.put("good", goodMap.get(id));
                }
                doctorMap.put(id, allGoodMap);
            }
        }
        return doctorMap;
    }

    @Override
    public List<DoctorVO> getMyDoctorList(Long patientId,Integer accountStatus) {
        String sql = "select d.id as doctorId, " +
                "d.name as name, " +
                "d.head_url as photo, " +
                "d.title_id as titleId, " +
                "d.expertise as expertise, " +
                "d.hospital_id as hospitalId, " +
                "d.hospital_name as hospital, " +
                "d.department_id as departmentId, " +
                "d.status as authStatus, " +
                "d.custom_department as department " +
                "from doctor d, patient_personal_doctor r where"
                + " r.relation_flag = 0 and r.patient_id = ? and"
                + " d.id=r.doctor_id and d.account_status = ? order"
                + " by r.create_at asc";
        return super.sqlQuery(DoctorVO.class, sql, patientId,accountStatus);
    }

    @Override
    public Page<DoctorVO> getDoctorsByUcDoctorId(List<Long> ucDoctorId, int page, int num) {
        String queryStr = StringUtil.convertCollection(ucDoctorId);
        if (StringUtils.isNotEmpty(queryStr)) {
            String sql = "select DISTINCT d.id as doctorId, " +
                    "d.name as name, " +
                    "d.register_flag as registerFlag, " +
                    "d.head_url as photo, " +
                    "d.head_url as photoStr, " +
                    "d.career_type as careerType, " +
                    "d.title_id as titleId, " +
                    "d.expertise as expertise, " +
                    "d.hospital_id as hospitalId, " +
                    "d.hospital_name as hospital, " +
                    "d.department_id as departmentId, " +
                    "d.status as authStatus, " +
                    "d.custom_department as department, " +
                    "dr.agency_id as agencyId, " +
                    "d.uc_user_id as doctorUserId, " +
                    "d.common_config_item as commonConfigItem, " +
                    "h.address as hospitalAddress " +
                    "from doctor d, dr_record_relation dr,dr_hospital h where d.uc_user_id in(" + queryStr + ") and d.account_status = 0 and d.id = dr.doctor_id and d.hospital_id = h.id " +
                    "order by field(d.uc_user_id, " +
                    queryStr + ")";
            return super.pagedSqlQuery(DoctorVO.class, sql, page, num);
        }
        return Page.buildEmptyPage(page, num);
    }
}
