package com.naiterui.ehp.bs.doctor.dao.impl;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.common.repository.hibernate.CompatibleBaseDaoImpl;
import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.domain.PatientPersonDoctor;
import com.naiterui.ehp.bs.doctor.dao.IPatientDao;
import com.naiterui.ehp.bs.doctor.mapper.PatientMapper;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import com.naiterui.ehp.bs.doctor.utils.RedisUtils;
import com.naiterui.ehp.bs.doctor.vo.AttentionVo;
import com.naiterui.ehp.bs.doctor.vo.PatientNameVO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class PatientDaoImpl extends CompatibleBaseDaoImpl<Patient, Long> implements IPatientDao {

    @Resource
    private PatientMapper patientMapper;

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientDaoImpl.class);
    @Override
    public void saveOrUpdate(Patient patient) {
        patient.setChangedAt(new Date());
        super.saveOrUpdate(patient);
    }

    @Override
    public void update(Patient patient) {
        patient.setChangedAt(new Date());
        super.update(patient);
    }

    @Override
    public PatientPersonDoctor findPatientPersonDoctorById(Long patientId) {
        String pdHql = "from PatientPersonDoctor where personPK.patientId=? order by createAt ASC";
        List<PatientPersonDoctor> personalDoctors = super.findForAny(pdHql, patientId);
        if (personalDoctors.size() > 0) {
            return personalDoctors.get(0);
        }
        return null;
    }

    @Override
    public List<Long> findAllPatientBindDoctor(Long patientId) {
        String pdHql = "SELECT personPK.doctorId  from PatientPersonDoctor where personPK.patientId=? ";
        List<Long> drIds = super.findForAny(pdHql, patientId);
        return drIds;
    }

    @Override
    public List<Patient> findAllPatientByIds(List<Long> patientIds) {
        if (CollectionUtils.isEmpty(patientIds)) {
            return null;
        }
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();
        detachedCriteria.add(Restrictions.in("id", patientIds));
        return super.findByCriteria(detachedCriteria);
    }

    /**
     * Modified by Liudelong 2015年12月3日 添加对备注名的搜索
     * @param name 搜索关键字
     * @param doctorId 医生ID
     * @return 患者对象列表
     * @see IPatientDao#findPatientByName(java.lang.String)
     */
    @Override
    public List<Patient> findPatientByName(String name, Long doctorId, String patientIds) {
        // 从缓存中获取医生患者关系
        Object patientResult = null;
        try {
            patientResult = RedisUtils.get(PropertyValueConstants.DOCTOR_PATIENT_SEARCH_KEY + name);
        } catch (Exception e) {
            LOGGER.error("从redis中通过key搜索获取患者关系异常,key=" + name, e);
        }
        if (patientResult != null && patientResult instanceof List) {
            return (List<Patient>) patientResult;
        }

        List<Patient> resultList = new ArrayList<>();// 最终结果

        /*
         * 全匹配
         */
        String allMatchHql = "from Patient where id in (" + patientIds + ") and (name= ? or nickName= ?) ";
        List<Patient> list = super.find(allMatchHql, name, name);

        /* 模糊匹配 Modified BY liudelong @ 2015-12-07 按用户名搜索或者备注名搜索 */
        String fuzzyHql = "from Patient where id in (" + patientIds + ") and (name like ? or nickName like ?) ";
        List<Patient> fuzzyList = super.find(fuzzyHql, "%" + name + "%", "%" + name + "%");

        /*
         * 备注名全匹配
         */
        String remarkNameAllMatchHql = "from DrPatientRemarkname dpn where dpn.doctorId=? and remarkName = ?";
        List<DrPatientRemarkname> drpRemarkNameAllMatchList = super.findForAny(remarkNameAllMatchHql, doctorId, name);

        /* 模糊匹配 从患者备注名表中模糊查询某个医生下的备注名 */
        String ramarkNameHql = "from DrPatientRemarkname dpn where dpn.doctorId=? and remarkName like ?";
        List<DrPatientRemarkname> drpRemarkNameList = super.findForAny(ramarkNameHql, doctorId, "%" + name + "%");
        /*
         * 把查询结果放入Set中
         */
        Map<Long, Patient> patientMap = new TreeMap<>();
        Map<Long, Long> remarkedPatientMap = new TreeMap<>();
        Set<Long> idsSet = new LinkedHashSet<>();
        drpRemarkNameAllMatchList.forEach(drPatientRemarkname -> {
            idsSet.add(drPatientRemarkname.getPatientId());
            remarkedPatientMap.put(drPatientRemarkname.getPatientId(), drPatientRemarkname.getPatientId());
        });
        list.forEach(patient -> {
            idsSet.add(patient.getId());
            patientMap.put(patient.getId(), patient);
        });
        drpRemarkNameList.forEach(drPatientRemarkname -> {
            idsSet.add(drPatientRemarkname.getPatientId());
            remarkedPatientMap.put(drPatientRemarkname.getPatientId(), drPatientRemarkname.getPatientId());
        });
        fuzzyList.forEach(patient -> {
            idsSet.add(patient.getId());
            patientMap.put(patient.getId(), patient);
        });

        List<Patient> remakedPatientList = new ArrayList<>();
        Set<Long> remarkedPatientIds = remarkedPatientMap.keySet();// 备注名全匹配或者部分匹配的记录Set

        if (remarkedPatientIds != null && remarkedPatientIds.size() > 0) {
            remakedPatientList = this.findAllPatientByIds(Arrays.asList(remarkedPatientIds.toArray(new Long[] {})));
            for (Patient patient : remakedPatientList) {
                patientMap.put(patient.getId(), patient);
            }
        }

        for (Long pid : idsSet) {
            Patient patient = patientMap.get(pid);
            if (patient == null) {
                continue;
            }
            resultList.add(patient);
        }

        // 将值存放在redis中
        try {
            if (resultList.size() > 0) {
                RedisUtils.set(PropertyValueConstants.DOCTOR_PATIENT_LIST_KEY + name, resultList, PropertyValueConstants.DOCTOR_CACHE_DATE);
            }
        } catch (Exception e) {
            LOGGER.error("从redis中存放key搜索获取患者关系异常,key=" + name, e);
        }

        return resultList;
    }

    // SQL查询
    @Override
    public Long findCountPatientByDoctorId(Long doctorId) {
        String sql = "select count(patient_id) from patient_personal_doctor where doctor_id = ? ";
        List list = super.findBySQLQuery(sql, doctorId);
        if (list == null || list.size() <= 0) {
            return 0L;
        }
        if (list.get(0) != null) {
            BigInteger value = (BigInteger) (list.get(0));
            if (value != null) {
                return value.longValue();
            }
        }
        return 0L;
    }

    @Override
    public List<AttentionVo> findAttentListByDoctorId(Long doctorId) {
        // 查询粉丝id
        String sql = "select patient_id,create_at from attend where doctor_id = ? order by create_at desc ";
        List<Object[]> list = super.findBySQLQuery(sql, doctorId);
        List<AttentionVo> result = new ArrayList<>();
        if (list != null && list.size() > 0) {
            for (Object[] aList : list) {
                AttentionVo vo = new AttentionVo();
                BigInteger value = (BigInteger) (aList[0]);
                if (value == null) {
                    continue;
                }
                vo.setPatientId(value.longValue());
                Date date = (Date) (aList[1]);
                if (date == null) {
                    continue;
                }
                vo.setCreatedAt(date.getTime());
                result.add(vo);
            }
        }
        return result;
    }

    @Override
    public List<Long> findPatientListByDoctorId(Long doctorId) {

        // 查询粉丝id
        String sql = "select patient_id from patient_personal_doctor where relation_flag = 0 and doctor_id = ?";
        List<BigInteger> list = super.findBySQLQuery(sql, doctorId);
        List<Long> result = Optional.ofNullable(list).orElse(Lists.newArrayList())
                                    .stream()
                                    .filter(Objects::nonNull)
                                    .map(BigInteger::longValue)
                                    .collect(Collectors.toList());

        return result;
    }

    /**
     * <根据微信unionId获取患者信息>
     * @param unionId
     * @return Patient <返回值描述>
     * @Throws 异常信息
     * @History 2015-9-13 下午12:03:37 by guoyongxiang
     */
    @Override
    public Patient getPatientByUnionId(String unionId) {
        return super.findOne("from Patient where unionId=?", unionId);
    }

    /**
     * 根据微信unionId获取患者信息 此方法不加锁查询
     * @Author fanjiandong
     * @Date 2016年5月3日
     * @since 1.0.0
     * @param unionId
     * @return
     */
    @Override
    public Patient getPatientById(String unionId) {
        String hql = "from Patient where unionId=?";
        return super.findOne(hql, unionId);
    }

    /**
     * 根据医生ID患者姓名模糊查询患者名
     * <p>
     * 1.查询指定医生ID的患者，先查询设置过备注名的患者
     * 2.排除该医生设置备注名的所有患者,根据姓名或昵称查询
     * 3.合并查询结果
     * select pa.*,parn.remark_name from
     * (
     * select id,name,nick_name from patient where id in(select patient_id from
     * dr_patient_remarkname where doctor_id=15 and remark_name like '%强%')
     * UNION
     * select id,name,nick_name from patient
     * where
     * id in (select patient_id from patient_personal_doctor where doctor_id=15
     * and patient_id not in (select patient_id from dr_patient_remarkname where
     * doctor_id=15 and remark_name <> ''))
     * and
     * (name like '%强%' or (nick_name like '%强%' and (name='' or name is null))
     * )
     * ) as pa left join dr_patient_remarkname as parn on parn.doctor_id=15 and
     * pa.id=parn.patient_id
     * </p>
     * PatientDaoImpl.getPatientNameByDoctorId()
     * @Author guoyongxiang
     * @Date 2016年2月27日
     * @since 2.2.0
     * @param doctorId
     * @param name
     * @return
     */
    @Override
    public Map<Long, PatientNameVO> getPatientNameByDoctorId(Long doctorId, String name) {
        // 1. 查询符合条件的患者ID列表
        List<Long> patientIds = patientMapper.getPatientIdsByDoctorId(doctorId, name);
        if (patientIds == null || patientIds.isEmpty()) {
            return Maps.newHashMap();
        }

        // 2. 根据ID列表查询详细信息
        List<PatientNameVO> patientNameVOList = patientMapper.getPatientDetailsByIds(doctorId, patientIds);

        Map<Long, PatientNameVO> resultMap  = new HashMap<>();
        patientNameVOList.forEach(patientNameVO -> {
            PatientNameVO vo = new PatientNameVO();
            vo.setId((patientNameVO.getId()));
            String paName = patientNameVO.getName();
            vo.setName(paName == null ? "" : paName);
            String paNickname = patientNameVO.getNickname();
            vo.setNickname(paNickname == null ? "" : paNickname);
            String headUrl = patientNameVO.getHeadUrl();
            vo.setHeadUrl(headUrl == null || "/0".equals(headUrl) ? "" : headUrl);
            String paRemark = patientNameVO.getRemarkName();
            vo.setRemarkName(paRemark == null ? "" : paRemark);
            resultMap.put(vo.getId(), vo);
        });
        return resultMap;
    }

    /*
     * 获取患者map(id,实体)
     * IPatientDao.getPatientMap()
     */
    @Override
    public Map<Long, Patient> getPatientMap(Set<Long> patientIds) {

        Map<Long, Patient> resultMap = new HashMap<>();
        if (null != patientIds && !patientIds.isEmpty()) {
            String patientIdStr = patientIds.toString();
            patientIdStr = patientIdStr.substring(1, patientIdStr.length() - 1);
            List<Patient> patientList = super.find(" FROM Patient WHERE id in (" + patientIdStr + ")");
            if (null != patientList && !patientList.isEmpty()) {
                for (Patient patient : patientList) {
                    resultMap.put(patient.getId(), patient);
                }
            }
        }
        return resultMap;
    }

    /**
     * 根据医生Id查询患者列表
     * @Author YongYang
     * @Date 2017年3月2日
     * @since 1.0.0
     * @param doctorId
     * @return
     */
    @Override
    public List<?> findPatientList(Long doctorId) {
       String sql = "SELECT patient_id FROM patient_personal_doctor WHERE relation_flag = 0 and doctor_id = ?"
                + " AND NOT EXISTS(SELECT * FROM patient PA WHERE PA.id = patient_id AND PA.account_status = 1)";
        List<?> list = super.findBySQLQuery(sql, doctorId);

        return list;
    }

    /**
     * 批量查询患者id
     * @Author YongYang
     * @Date 2017年3月2日
     * @since 1.0.0
     * @param doctorId
     * @return
     */
    @Override
    public List<Long> findPatientIdList(String patientIds) {
        String sql = "SELECT id FROM patient WHERE id IN(" + patientIds + ") AND account_status = 0 ";
        List<Long> list = super.findBySQLQuery(sql);
        return list;
    }

    @Override
    public List<Patient> getPatientByUcId(Long patientUcUserId) {
        return super.find("from Patient where uc_user_id=?", patientUcUserId);
    }

    @Override
    public List<Patient> getPatientByIds(String ids) {
        return super.find("from Patient where id in (" + ids + ")");
    }

    @Override
    public List<Patient> getPatientByUcIds(String ucIds) {
        return super.find("from Patient where uc_user_id in (" + ucIds + ")");
    }

}
