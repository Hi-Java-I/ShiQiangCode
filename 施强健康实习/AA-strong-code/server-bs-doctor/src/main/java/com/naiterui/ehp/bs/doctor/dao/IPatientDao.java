package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.domain.PatientPersonDoctor;
import com.naiterui.ehp.bs.doctor.vo.AttentionVo;
import com.naiterui.ehp.bs.doctor.vo.PatientNameVO;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IPatientDao extends IEntityDao<Patient, Long> {

    /**
     * <更新>
     *
     * @param patient void <返回值描述>
     *
     * @Throws 异常信息
     * @History 2015年11月3日 下午6:20:28 by Amber
     */
    @Override
    void saveOrUpdate(Patient patient);

    /**
     * 更新患者信息
     * IPatientDao.update()
     *
     * @param patient
     *
     * @Author fangguanhong
     * @Date 2016-3-9
     * @since 1.0.0
     */
    @Override
    void update(Patient patient);

    /**
     * <根据患者id列表查询所有患者信息>
     * <对于好评列表和粉丝列表，查询患者的时候，和患者当前状态无关>
     * @param ids
     * @return List<Patient> <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月22日 下午4:39:04 by chenlin
     */
    List<Patient> findAllPatientByIds(List<Long> ids);

    /**
     * 根据患者id返回患者绑定医生的信息列表
     * @Author fanjiandong
     * @Date 2016年5月18日
     * @since 1.0.0
     * @param patientId
     * @return
     */
    PatientPersonDoctor findPatientPersonDoctorById(Long patientId);

    /**
     * 获取患者绑定医生列表集合
     * @Author fanjd
     * @Date 2017年9月14日
     * @since 1.0.0
     * @param patientId
     * @return
     */
    List<Long> findAllPatientBindDoctor(Long patientId);

    /**
     * <根据患者名称模糊查询患者>
     * <详细描述>
     * @param name 查询关键字
     * @param doctorId 医生ID
     * @param patientIds 已知的患者IDs(','拼接)
     * @return List<Patient> <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月22日 下午4:42:30 by chenlin
     */
    List<Patient> findPatientByName(String name, Long doctorId, String patientIds);

    // SQL查询

    /**
     * <根据医生id查询患者数量>
     * <详细描述>
     * @param doctorId
     * @return Long <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月23日 下午6:23:00 by chenlin
     */
    Long findCountPatientByDoctorId(Long doctorId);

    /**
     * <根据医生id查询关注医生的粉丝列表>
     * <详细描述>
     * @param doctorId
     * @return List<Long> <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月23日 下午6:23:04 by chenlin
     */
    List<AttentionVo> findAttentListByDoctorId(Long doctorId);

    /**
     * <根据医生id查询医生患者列表>
     * <详细描述>
     * @param doctorId
     * @return List<Long> <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月23日 下午6:23:04 by chenlin
     */
    List<Long> findPatientListByDoctorId(Long doctorId);

    /**
     * <根据微信unionId获取患者信息>
     * @param unionId
     * @return Patient <返回值描述>
     * @Throws 异常信息
     * @History 2015-9-13 下午12:03:37 by guoyongxiang
     */
    Patient getPatientByUnionId(String unionId);

    /**
     * 根据微信unionId获取患者信息 此方法不加锁
     * @Author fanjiandong
     * @Date 2016年5月3日
     * @since 1.0.0
     * @param unionId
     * @return
     */
    Patient getPatientById(String unionId);

    /**
     * 根据医生ID患者姓名模糊查询患者名
     * PatientDaoImpl.getPatientNameByDoctorId()
     * @Author guoyongxiang
     * @Date 2016年2月27日
     * @since 2.2.0
     * @param doctorId
     * @param name
     * @return
     */
    Map<Long, PatientNameVO> getPatientNameByDoctorId(Long doctorId, String name);

    /**
     * 获取患者map(id,实体)
     * IPatientDao.getPatientMap()

     * @Date 2016年3月29日
     * @since 2.2.1
     * @param patientIds
     * @return
     */
    Map<Long, Patient> getPatientMap(Set<Long> patientIds);

    /**
     * 根据医生Id查询患者列表
     * @Author YongYang
     * @Date 2017年3月2日
     * @since 1.0.0
     * @param doctorId
     * @return
     */
    List<?> findPatientList(Long doctorId);

    /**
     * 批量查询患者id
     * IPatientDao.findPatientNameList()
     * @Author YongYang
     * @Date 2017年3月31日
     * @since 1.0.0
     * @param patientIds
     * @return
     */
    List<Long> findPatientIdList(String patientIds);

    /**
     * 根据ucUserId查询patient
     * @param patientUcUserId
     * @return
     */
    List<Patient> getPatientByUcId(Long patientUcUserId);

    /**
     * 根据id查询
     * @param ids
     * @return
     */
    List<Patient> getPatientByIds(String ids);

    List<Patient> getPatientByUcIds(String ucIds);
}
