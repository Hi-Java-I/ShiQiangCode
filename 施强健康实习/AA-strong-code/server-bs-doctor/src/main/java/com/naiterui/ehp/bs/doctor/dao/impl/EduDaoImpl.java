package com.naiterui.ehp.bs.doctor.dao.impl;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.education.EduAnalysis;
import com.naiterui.ehp.bp.domain.education.EduDoctorFilter;
import com.naiterui.ehp.bp.domain.education.EduInfo;
import com.naiterui.common.repository.hibernate.CompatibleBaseDaoImpl;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.IEduDao;

@Repository
public class EduDaoImpl extends CompatibleBaseDaoImpl<EduInfo, Long> implements IEduDao {

    @Override
    public List<EduInfo> getPrivateEduList(Long doctorId, Integer departmentId, int startIndex, int pageSize) {
        /*
         * 按医生筛选
         */
        StringBuilder sb = new StringBuilder(" select temp.id, temp.edu_title eduTitle, edu_origin eduOrigin, edu_url eduUrl from ( ");
        sb.append(" ( SELECT * FROM edu_info edu ");
        sb.append(" WHERE EXISTS (select edu_id from edu_doctor where edu.id=edu_id and doctor_id=? ) ");
        // 没有删除过的
        sb.append(" AND NOT EXISTS (select edu_id from edu_doctor_filter where edu.id=edu_id and doctor_id=? ) ");
        sb.append(" AND edu_type=? ");
        sb.append(" AND is_available=? ");
        sb.append(" ORDER BY has_dept ASC, created_at DESC, id ASC ");

        sb.append(" ) UNION ( ");

        /*
         * 按医生科室筛选
         */
        sb.append(" SELECT * FROM edu_info edu ");
        sb.append(" WHERE EXISTS (select edu_id from edu_department where edu.id=edu_id and department_id=? ) ");
        // 没有删除过的
        sb.append(" AND NOT EXISTS (select edu_id from edu_doctor_filter where edu.id=edu_id and doctor_id=? ) ");
        sb.append(" AND edu_type=? ");
        sb.append(" AND has_dept=? ");
        sb.append(" AND is_available=? ");
        sb.append(" ORDER BY has_dept ASC, created_at DESC, id ASC )");
        sb.append(" ) temp ORDER BY temp.has_dept ASC, temp.created_at DESC, temp.id ASC limit ?,? ");
        List<EduInfo> list = super.sqlQuery2Bean(EduInfo.class, sb.toString(),
                                                 doctorId, doctorId, EduInfo.EDU_TYPE_PRIVATE, EduInfo.IS_AVAILABLE_TRUE, departmentId,
                                                 doctorId, EduInfo.EDU_TYPE_PRIVATE, EduInfo.HAS_DEPT_TRUE, EduInfo.IS_AVAILABLE_TRUE,
                                                 startIndex, pageSize);
        return list;
    }

    @Override
    public List<EduInfo> getPublicEduListByDepartment(Long doctorId, Integer departmentId, int startIndex, int pageSize) {
        StringBuilder sb = new StringBuilder(" FROM EduInfo edu ");
        sb.append(" WHERE EXISTS (select eduId from EduDepartment where edu.id=eduId and departmentId=? ) ");
        // 没有删除过的
        sb.append(" AND NOT EXISTS (select eduId from EduDoctorFilter where edu.id=eduId and doctorId=? ) ");
        sb.append(" AND eduType=? ");
        sb.append(" AND hasDept=? ");
        sb.append(" AND isAvailable=? ");
        sb.append(" ORDER BY eduType ASC, createdAt DESC, id ASC ");
        List<EduInfo> list = super.findByLimit(sb.toString(), startIndex, pageSize, new Object[]{departmentId, doctorId, EduInfo.EDU_TYPE_PUBLIC,
                EduInfo.HAS_DEPT_TRUE, EduInfo.IS_AVAILABLE_TRUE});
        return list;
    }

    @Override
    public List<EduInfo> getNoDeptPublicEduList(Long doctorId, int startIndex, int pageSize) {
        StringBuilder sb = new StringBuilder(" FROM EduInfo edu ");
        sb.append(" WHERE hasDept=? ");
        sb.append(" AND eduType=? ");
        // 没有删除过的
        sb.append(" AND NOT EXISTS (select eduId from EduDoctorFilter where edu.id=eduId and doctorId=? ) ");
        sb.append(" AND isAvailable=? ");
        sb.append(" ORDER BY createdAt DESC, id ASC ");
        List<EduInfo> list = super.findByLimit(sb.toString(), startIndex, pageSize,
                                               new Object[]{EduInfo.HAS_DEPT_FALSE, EduInfo.EDU_TYPE_PUBLIC, doctorId, EduInfo.IS_AVAILABLE_TRUE});
        return list;
    }

    @Override
    public List<EduInfo> getCommonEdu(Long doctorId) {
        String hql = " from EduInfo where eduType=? and isAvailable=? ";
        return super.find(hql, EduInfo.EDU_TYPE_COMMON, EduInfo.IS_AVAILABLE_TRUE);
    }

    @Override
    public EduDoctorFilter getEduDelRelation(Long doctorId, Long eduId) {
        String hql = " from EduDoctorFilter where doctorId=? and eduId=? ";
        List<EduDoctorFilter> list = super.findForAny(hql, new Object[]{doctorId, eduId});
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    @Override
    public Map<Long, Integer> getEduReadCount(Set<Long> eduIds, Long doctorId) {
        String sql = " SELECT edu_id, SUM(read_count) FROM edu_analysis WHERE doctor_id=? and edu_id in (" + StringUtil.convertListToStr(eduIds)
                + ") group by edu_id ";
        List<Object[]> resultList = super.findBySQLQuery(sql, doctorId);
        Map<Long, Integer> map = new HashMap<>();
        if (null != resultList) {
            for (Object[] objArray : resultList) {
                Long eduId = Long.valueOf(String.valueOf(objArray[0]));
                Integer readCount = Integer.valueOf(String.valueOf(objArray[1]));
                map.put(eduId, readCount);
            }
        }
        return map;
    }

    @Override
    public int getEduTotalCount(Long doctorId, Integer departmentId) {
        StringBuilder sb = new StringBuilder(" SELECT COUNT(DISTINCT id) FROM edu_info edu ");
        // 个性化
        sb.append(" WHERE (( edu_type=? AND EXISTS (select edu_id from edu_doctor where edu.id=edu_id and doctor_id=?))");
        // 按科室[个性化+公共]
        sb.append(
                " OR ( (edu_type=? or edu_type=?) AND has_dept=? AND EXISTS (select edu_id from edu_department where edu.id=edu_id and department_id=?)) ");
        // 公共[无科室]
        sb.append(" OR ( edu_type=? AND has_dept=? )) ");
        // 没有删除过的
        sb.append(" AND NOT EXISTS (select edu_id from edu_doctor_filter where edu.id=edu_id and doctor_id=? ) ");
        sb.append(" AND is_available=? ");
        @SuppressWarnings("rawtypes")
        List list = super.findBySQLQuery(sb.toString(),
                                         EduInfo.EDU_TYPE_PRIVATE, doctorId, EduInfo.EDU_TYPE_PRIVATE, EduInfo.EDU_TYPE_PUBLIC,
                                         EduInfo.HAS_DEPT_TRUE, departmentId, EduInfo.EDU_TYPE_PUBLIC, EduInfo.HAS_DEPT_FALSE, doctorId,
                                         EduInfo.IS_AVAILABLE_TRUE);
        if (list == null || list.size() <= 0) {
            return 0;
        }
        if (list.get(0) != null) {
            BigInteger value = (BigInteger) list.get(0);
            if (value != null) {
                return value.intValue();
            }
        }
        return 0;
    }

    @Override
    public List<EduInfo> getEduInfoByUrl(String eduUrl) {
        String hql = " from EduInfo where eduUrl=? and isAvailable=? ";
        return super.find(hql, eduUrl, EduInfo.IS_AVAILABLE_TRUE);
    }

    @Override
    public List<EduAnalysis> getReadCount(Long id, Long doctorId) {
        String hql = " from EduAnalysis where eduId=? and doctorId=? ";
        return super.findForAny(hql, new Object[]{id, doctorId});
    }

}
