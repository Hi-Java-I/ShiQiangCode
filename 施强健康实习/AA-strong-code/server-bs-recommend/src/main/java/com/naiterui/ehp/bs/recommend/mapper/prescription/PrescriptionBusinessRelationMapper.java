package com.naiterui.ehp.bs.recommend.mapper.prescription;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.request.prescription.PrescriptionBusinessRelationRequest;
import com.drstrong.health.common.response.prescription.PrescriptionJumpDetailsResponse;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionBusinessRelation;

import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.bo.RelationPrescriptionBO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 处方业务关联表 Mapper 接口
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-12-15
 */
@Mapper
public interface PrescriptionBusinessRelationMapper extends BaseMapper<PrescriptionBusinessRelation> {
    /**
     * 批量保存处方与业务关联关系。
     * 此方法接受一个处方业务关联请求对象列表，并将它们批量插入到数据库中。
     *
     * @param relationRequests 处方业务关联请求对象列表
     */
    void batchInsert(List<PrescriptionBusinessRelationRequest> relationRequests);


    /**
     * 查询推荐处方关联协定方
     *
     * @param prescriptionSn
     */
    List<RelationPrescriptionBO> queryRelationPrescription(String prescriptionSn);


    /**
     * 通过businessCodes和relationBusinessTypes查询关联
     *
     * @param businessCodes
     * @param relationBusinessTypes
     * @return
     */
    List<PrescriptionBusinessRelation> getByBusinessCodesAndRelationBusinessTypes(@Param("businessCodes") List<String> businessCodes, @Param("relationBusinessTypes") List<Integer> relationBusinessTypes);

    List<PrescriptionBusinessRelation> getPrescriptionBusinessRelationList(@Param("businessType") Integer businessType, @Param("businessCodeList") Set<String> businessCodeList);
    List<PrescriptionJumpDetailsResponse> getPrescriptionJumpDetails(@Param("instanceIds") List<Long> instanceIds);
    List<PrescriptionBusinessRelation> listBusinessRelationByIds(List<Long> relationIds);

    IPage<PrescriptionInstanceRelation> pageQueryPatientPrescription(Page<PrescriptionInstanceRelation> page, @Param("doctorUcId") Long doctorUcId, @Param("patientUcId") Long patientUcId, @Param("patientProfileIds") List<Long> patientProfileIds);
}
