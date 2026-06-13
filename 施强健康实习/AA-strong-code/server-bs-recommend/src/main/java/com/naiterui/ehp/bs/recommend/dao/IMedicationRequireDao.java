package com.naiterui.ehp.bs.recommend.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.ehp.bs.recommend.bean.MedicationRequire;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/5 下午4:43
 * @since 1.0.0
 */
public interface IMedicationRequireDao extends IEntityDao<MedicationRequire, Long> {

    /**
     * 根据外部ID查询求药单数量
     * IMedicationRequireDao.getMedicationRequireByExtIdCount()
     *
     * @param doctorId
     * @param patientId
     * @param extId
     * @return
     * @Author guoyongxiang
     * @Date 2016年4月20日
     * @since 2.3.0
     */
    long countByDoctorIdAndPatientIdAndExtId(Long doctorId, Long patientId, String extId);


    /**
     * 根据医生患者ID分页查询求药记录
     * MedicationRequireDaoImpl.getRequiresByPage()
     *
     * @param patientId
     * @return
     * @Author guoyongxiang
     * @Date 2016年4月20日
     * @since 2.3.0
     */
    Page<MedicationRequire> findByPatientIdAndStatus(Long patientId, Integer status, PageParamVO pageVO);

    /**
     * 根据医生和申请状态查询求药列表
     *
     * @param doctorId
     * @param applyStatus
     * @return
     */
    Page<MedicationRequire> findByDoctorIdAndApplyStatusOrderByIdDesc(Long doctorId, Integer applyStatus, PageParamVO pageVO);

    /**
     * 根据医生查询已续方和已暂停用药 求药列表
     *
     * @param doctorId
     * @param applyStatus
     * @return
     */
    Page<MedicationRequire> findByDoctorIdAndApplyStatusGreaterThanOrderByIdDesc(Long doctorId, Integer applyStatus, PageParamVO pageVO);


    /**
     * 根据处方id获取非自动过期的续方申请
     *
     * @param formerRecommendId 处方id
     * @return {@link List}<{@link MedicationRequire}>
     */
    List<MedicationRequire> getNotExpireMedicationRequireByFormerRecommendId(Long formerRecommendId);

    /**
     * 根据处方id获取最近的一条续方申请
     *
     * @param formerRecommendId 处方id
     * @return {@link MedicationRequire}
     */
    MedicationRequire getLatestMedicationRequireByFormerRecommendId(Long formerRecommendId);

    /**
     * 根据医生查询求药列表
     *
     * @param doctorId
     * @return
     */
    Page<MedicationRequire> findByDoctorIdOrderByIdDesc(Long doctorId, PageParamVO pageVO);

    MedicationRequire findFirstByFormerRecommendId(Long formerRecommendId);

    Integer countByDoctorIdAndApplyStatusIn(Long doctorId, Collection<Integer> status);

    List<MedicationRequire> findToHandleData();

    List<MedicationRequire> getMedicationRequireByDoctorIdList(List<Long> ucDoctorIdList, Integer applyStatus);

    List<MedicationRequire> listMedicationRequireByRecommendIds(Set<Long> recommendIds);

    List<MedicationRequire> listMedicationRequireByParentInstanceSnList(Set<String> parentInstanceSnList);



    /**
     *
     * @param ucPatientList
     * @return
     */
    List<MedicationRequire> getYesterdayMedicationRequires(Set<Long> ucPatientList);

    /**
     * 变更求药状态
     */
    void updateMedicationRequireApplyStatus(Long requireId, Integer applyStatus, Integer applySubStatus);

    List<MedicationRequire> getMedicationRequireListByIdList(List<Long> idList);

    MedicationRequire getMedicationRequireById(Long requireId);

    List<MedicationRequire> getNotExpireMedicationRequireByParentInstanceSn(String parentInstanceSn);

    void updateMedicationRequireApplySubStatus(Long requireId, Integer applySubStatus, String parentInstanceSn);

    List<MedicationRequire> listMedicationRequireByNewParentInstanceSnList(Set<String> newParentInstanceSnList);

    List<MedicationRequire> listMedicationRequireByUcPatientIdAndDoctorIdList(Long ucPatientId, List<Long> ucDoctorIdList);
}
