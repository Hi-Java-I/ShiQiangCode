package com.naiterui.ehp.bs.recommend.service.combination;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionCategoryEntity;
import com.naiterui.ehp.bs.recommend.vo.combination.CombinationPrescriptionCategoryVO;

import java.util.List;

/**
* @author Zan421
* @description 针对表【combination_prescription_category(组合方关联分类表)】的数据库操作Service
* @createDate 2025-05-08 15:58:11
*/
public interface ICombinationPrescriptionCategoryService extends IService<CombinationPrescriptionCategoryEntity> {

    /**
     * 空中药房—推荐方分类列表
     *
     * @param ucDoctorId
     * @return
     */
    List<CombinationPrescriptionCategoryVO> queryCombinationPrescriptionCategoryList(Long ucDoctorId);

    /**
     * 根据科室ID获取对应的诊断信息
     *
     * @param deptIdList
     * @return
     */
    List<DiagnosisVO> queryCommonDiagnosisListByDeptIdList(List<Long> deptIdList);

}