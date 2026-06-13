package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.ehp.bp.domain.PatientPersonDoctor;
import com.naiterui.ehp.bp.domain.PatientPersonDoctorPK;

import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * 医患关系实体dao
 * @author wangzehao
 */
public interface IPatientPersonDoctorDao extends IEntityDao<PatientPersonDoctor, PatientPersonDoctorPK> {

    /**
     * 根据医生+患者ids获取集合
     * IPatientPersonDoctorDao.getByPatientIds()
     *
     * @param doctorId
     * @param patientId
     *
     * @return
     *
     * @Author mudou
     * @Date 2016年11月17日
     * @since 2.6.5
     */
    List<PatientPersonDoctor> getByPatientIds(Long doctorId, Set<Long> patientId);


    List<PatientPersonDoctor> getByUcPatientIds(Long doctorId, Set<Long> ucPatientId);
    
    
    
    /**
     * 根据医生ID获取患者ID列表
     * IPatientPersonDoctorDao.getPatientIdsByDoctorId()
     * @Author guoyongxiang
     * @Date 2017年4月1日
     * @since 2.7.0
     * @param doctorId
     * @return
     */
    List<Long> getPatientIdsByDoctorId(Long doctorId);

    /**
     * 分页获取一段时间的新患者id
     * @Description
     * @param doctorId 医生ID
     * @param startTime 开始时间
     * @param pageParamVO 分页信息
     * @return
     * @History 2017年6月10日 by wangchuan
     */
    Page<PatientPersonDoctor> getByPeriods(Long doctorId, Date startTime, PageParamVO pageParamVO);

    /**
     * 获取某个时间以后的所有绑定该医生的数据
     *
     * @param doctorId  医生id
     * @param startTime 开始时间
     * @return {@link List}<{@link PatientPersonDoctor}>
     */
    List<PatientPersonDoctor> getAllByPeriods(Long doctorId, Date startTime);

    /**
     * 根据患者ID获取私人医生列表ID
     * @param patientId
     * @return
     */
    List<Long> getDoctorIdsByPatientId(Long patientId);

    /**
     * 初始化医生患者总数
     * @param doctorId
     * @return
     */
    Long getTotalPatientCount(Long doctorId);

    /**
     * 初始化医生今日患者数
     * @param doctorId
     * @param date
     * @return
     */
    Long getTodayPatientCount(Long doctorId,Date date);

    /**
     * 根据医生ID和患者ID集合，批量更新医患关系状态
     *
     * @param docotrId   医生ID
     * @param patientIds 患者ID集合
     *
     * @return
     */
    int updateRelationFlag(Long docotrId, List<Long> patientIds);

    /**
     * 根据医生ID获取时间段内对应的状态记录患者ID
     *
     * @param doctorId     医生ID
     * @param relationFlag 删除状态
     * @return 符合结果的患者ID集合
     */
    List<Long> getPatientIds(Long doctorId, Integer relationFlag);

    /**
     * 根据医生ID获取时间段内对应的状态记录
     *
     * @param doctorId     医生id
     * @param relationFlag 删除状态
     * @return {@link List}<{@link PatientPersonDoctor}>
     */
    List<PatientPersonDoctor> getPatientPersonDoctorByRelationFlag(Long doctorId, Integer relationFlag);



    List<PatientPersonDoctor> getPatientPersonDoctorByUserCenter(Long ucDoctorId, Long ucPatientId);

    /**
     * 获取医生注册时间范围的患者
     * @Description
     * @param doctorId 医生id
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @return
     */
    List<PatientPersonDoctor> getPatientPersonDoctorByUcDoctorIdAndRegisterTime(Long doctorId, Date startDate, Date endDate);

    /**
     * 获取一个时间段内一个医生绑定的患者个数
     *
     * @param doctorId  医生id
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return {@link Long}
     */
    Long countByTime(Long doctorId, Date startTime, Date endTime);


    /**
     * 获取医生未建档的患者
     *
     * @param doctorId 医生id
     * @param isArchive  患者是否建档
     * @return
     * @Description
     */
    List<PatientPersonDoctor> getPatientPersonDoctorByUcDoctorIdAndArchive(Long doctorId, List<Long> patientIdList, Integer isArchive);

    List<Long> getPatientIdListByPatientIdList(Long doctorId, List<Long> patientIdOnlineChineseList);

    /**
     * 分页查询不在patientIdList中的医生患者
     */
    Page<PatientPersonDoctor> findPatientPageListByDoctorId(Long doctorId, List<Long> patientIdList, PageParamVO pageParamVO);

    List<PatientPersonDoctor> findPatientListByDoctorId(Long doctorId, List<Long> patientIdList);

    Page<PatientPersonDoctor> getPatientPersonDoctorByUcDoctorIdAndRegisterTimeV2(Integer pageNo, Integer pageSize, Long doctorId, Date startDate, Date endDate, List<Long> ucPatientIds, Long projectId);
}
