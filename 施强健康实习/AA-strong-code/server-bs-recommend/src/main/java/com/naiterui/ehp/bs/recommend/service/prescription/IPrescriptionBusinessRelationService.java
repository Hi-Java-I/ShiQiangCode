package com.naiterui.ehp.bs.recommend.service.prescription;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.request.prescription.PrescriptionBusinessRelationRequest;
import com.drstrong.health.common.response.prescription.PrescriptionBusinessRelationResponse;
import com.drstrong.health.common.response.prescription.PrescriptionJumpDetailsResponse;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionBusinessRelation;
import com.naiterui.ehp.bs.recommend.bo.RelationPrescriptionBO;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 处方业务关联表 服务类
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-12-15
 */
public interface IPrescriptionBusinessRelationService extends IService<PrescriptionBusinessRelation> {

    List<PrescriptionBusinessRelation> getPrescriptionBusinessRelationList(Integer businessType, Set<String> businessCodeList);


    List<PrescriptionJumpDetailsResponse> getPrescriptionJumpDetails(List<Long> instanceIds);

    /**
     * 将处方与业务关联关系列表保存到数据库。
     * 此方法接受一个包含{@code PrescriptionBusinessRelationRequest}对象的列表，
     * 并将每个关联关系存储到数据持久层中。此操作可能涉及将关系映射到
     * 数据库表中，或者将其与现有记录进行关联。
     *
     * @param relationRequests 包含处方和业务关联关系的列表
     */
    void saveList(List<PrescriptionBusinessRelationRequest> relationRequests);


    @Transactional(rollbackFor = Exception.class)
    void updateByBusinessCode(List<PrescriptionBusinessRelationRequest> relationRequests);

    @Transactional(rollbackFor = Exception.class)
    void deleteByBusinessCode(String businessCode);

    /**
     * 根据 {@link PrescriptionBusinessRelationRequest} 提供的条件，检索对应的 {@link PrescriptionBusinessRelationResponse} 列表。
     * <p>
     * 此方法将根据 {@code relationRequest} 中的非空字段构造动态查询。
     * 每个非空字段都会作为 SQL WHERE 子句中的等值条件添加。
     * 'del_flag' 始终设为 0，意味着我们只关心未被删除的记录。
     * </p>
     *
     * @param relationRequest 包含潜在查询条件的请求对象。字段为 null 的不会被包含在查询条件中。
     * @return 符合查询条件的 {@link PrescriptionBusinessRelationResponse} 对象列表。
     * 如果没有记录匹配条件，则返回一个空列表。
     */
    List<PrescriptionBusinessRelationResponse> selectByPrescriptionBusinessRelationRequest(PrescriptionBusinessRelationRequest relationRequest);


    /**
     * 推荐处方关联的协定方查询
     *
     * @param prescriptionSn
     */
    List<RelationPrescriptionBO> queryRecommendPrescriptionRelationPrescription(String prescriptionSn);


    /**
     * 推荐处方关联子处方个数(非关联数量)
     *
     * @param prescriptionSn
     */
    Integer queryRecommendPrescriptionRelationCount(String prescriptionSn, Integer relationBusinessType);

    boolean removeByPrescriptionSn(String prescriptionSn);

    void logicRemoveByPrescriptionSn(String prescriptionSn, Date now, Long ucDoctorId);

    List<PrescriptionBusinessRelation> getByPrescriptionSn(String prescriptionSn);

    List<PrescriptionBusinessRelation> getByPrescriptionSns(Collection<String> prescriptionSns);

    List<PrescriptionBusinessRelation> listByPrescriptionSnList(List<String> prescriptionSnList);

    /**
     * 通过业务编码和关联业务类型删除关联
     *
     * @param businessCodes
     * @param relationBusinessTypes
     */
    void delByBusinessCodesAndRelationBusinessTypes(List<String> businessCodes, List<Integer> relationBusinessTypes);

    void delByIds(List<Long> prescriptionRelationIds);
}
