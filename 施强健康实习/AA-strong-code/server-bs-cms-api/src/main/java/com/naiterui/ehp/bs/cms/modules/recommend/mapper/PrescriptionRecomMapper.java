package com.naiterui.ehp.bs.cms.modules.recommend.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.recommend.bo.PrescriptionRecomAuditBO;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionRecom;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.*;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Set;


@DS(DsName.EHP)
public interface PrescriptionRecomMapper extends BaseMapper<PrescriptionRecom> {
    @Transactional(readOnly = true)
    Page<Diagnosis> searchChineseDiagnosis(@Param("page") IPage<Diagnosis> page, @Param("ew") Wrapper<Diagnosis> entityWrapper);

    @Transactional(readOnly = true)
    Page<Diagnosis> searchWesternDiagnosis(@Param("page") IPage<Diagnosis> page, @Param("ew") Wrapper<Diagnosis> entityWrapper);

    @Transactional(readOnly = true)
    List<Diagnosis> selectChineseDiagnosesByIds(@Param("ids") List<Long> ids);

    @Transactional(readOnly = true)
    List<Diagnosis> selectWesternDiagnosesByIds(@Param("ids") List<Long> ids);

    @Transactional(readOnly = true)
    List<ChineseMedicine> selectChineseMedicineByIds(@Param("ids") List<Long> ids);

    @Transactional(readOnly = true)
    List<Medicine> selectWesternMedicineByIds(@Param("ids") List<Long> ids);

    @Transactional(readOnly = true)
    List<Medicine> selectAllWesternMedicineByIds(@Param("ids") List<Long> ids);

    @Transactional(readOnly = true)
    List<Medicine> selectAllWesternMedicineBySkuCodes(@Param("skuCodes") Set<String> skuCodes);

    @Transactional(readOnly = true)
    Page<MedicineVO> searchChineseMedicine(@Param("page") IPage<MedicineVO> page, @Param("ew") Wrapper<MedicineVO> entityWrapper);

    @Transactional(readOnly = true)
    Page<MedicineVO> searchWesternMedicine(@Param("page") IPage<MedicineVO> page, @Param("ew") Wrapper<MedicineVO> entityWrapper,
                                           @Param("agencyIdList") List<Integer> agencyIdList, @Param("keyword") String keyword, @Param("num") Integer num);

    @Transactional(readOnly = true)
    Page<MedicineVO> searchWesternMedicineAndTongLuAgreement(@Param("page") IPage<MedicineVO> page, @Param("ew") Wrapper<MedicineVO> entityWrapper,
                                                             @Param("agencyIdList") List<Integer> agencyIdList, @Param("keyword") String keyword,
                                                             @Param("num") Integer num, @Param("agreementCategoryId") Long agreementCategoryId);

    @Transactional(readOnly = true)
    List<MedicineVO> findWesternMedicineByIds(@Param("agencyIdList") List<Integer> agencyIdList, @Param("medicineIdList") List<Long> medicineIdList, 
    		@Param("agencySize") Integer agencySize);

    @Transactional(readOnly = true)
    Page<PrescriptionRecom> selectPrescriptionRecomList(@Param("page") IPage<PrescriptionRecom> page, @Param("ew") Wrapper<PrescriptionRecom> entityWrapper);

    void updateStatus(@Param("id") Long id, @Param("status") Integer status, @Param("changedAt") Date changedAt, @Param("changedBy") String changedBy);

    void logicDelete(@Param("id") Long id, @Param("changedAt") Date changedAt, @Param("changedBy") String changedBy);

    void logicDeleteBatch(@Param("ids") List<Long> id, @Param("changedAt") Date changedAt, @Param("changedBy") String changedBy);

    void updateUsed(@Param("id") Long id, @Param("used") Integer used, @Param("changedAt") Date changedAt, @Param("changedBy") String changedBy);

    @Transactional(readOnly = true)
    Integer selectPrescriptionRecomByName(@Param("name") String name);

    @Transactional(readOnly = true)
    List<PrescriptionRecom> selectAll();

    /**
     * 根据ID查询处方推荐
     *
     * @param id 处方推荐ID
     * @return 处方推荐对象
     */
    String selectByMedicineTypeInfoId(Long id);

    void updateSnById(@Param("sn") String sn , @Param("id") Long id);


    @Transactional(readOnly = true)
    List<PrescriptionRecom> exportList(@Param("ew") QueryWrapper<PrescriptionRecom> entityWrapper);

    void updateEffective(@Param("prescriptionRecom") PrescriptionRecom prescriptionRecom);

    void associationById(@Param("prescriptionRecomId") Long prescriptionRecomId, @Param("associationId") String associationId);

    PrescriptionRecom getById(@Param("id") Long id);


    Integer selectCountByPrescriptionSn(@Param("prescriptionSn") String prescriptionSn);

    PrescriptionRecom selectByPrescriptionSn(@Param("prescriptionSn") String prescriptionSn);

    Long saveAuditRecord(@Param("param") PrescriptionRecomAuditBO bo);

    List<PrescriptionRecomAuditBO> getPrescriptionRecomAuditRemarkByPreIds(@Param("ids") List<Long> ids);
}
