package com.naiterui.ehp.bs.cms.modules.recommend.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryRecommendPrescriptionSortReq;
import com.drstrong.health.common.request.prescription.PrescriptionBusinessRelationRequest;
import com.drstrong.health.common.response.prescription.PrescriptionBusinessRelationResponse;
import com.drstrong.health.common.vo.prescription.ActivityRecordBO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityInfoBO;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityInfoDTO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.DrModifyPrescriptionRecomLogVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.Diagnosis;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@FeignClient(name = ServiceNameConstants.RECOMMEND, configuration = BusinessFeignClientsConfiguration.class)
public interface IRecomFeignClient {

    @PostMapping("/inner/recom/cms/esign/pharmacist/add")
    void signUserAdd(@RequestParam("pharmacistId") Long pharmacistId, @RequestParam("name") String name, @RequestParam("idCard") String idCard,
                     @RequestParam("phone") String phone) throws BusinessException;

    /**
     * 处方审核
     */
    @PostMapping("/inner/recom/cms/audit")
    void audit(@RequestParam("recomId") Long recomId, @RequestParam("status") Integer status, @RequestParam("remark") String remark,
               @RequestParam("pharmacistId") Long pharmacistId, @RequestParam("force") Integer force,
               @RequestParam("signPwd") String signPwd) throws BusinessException;

    /**
     * 设置审核开关
     */
    @PostMapping("/inner/recom/cms/audit/config")
    void setAuditConfig(@RequestParam("auditType") Integer auditType, @RequestParam("remark") String remark,
                        @RequestParam("operator") String operator) throws BusinessException;

    /**
     * 处方信息
     */
    @GetMapping("/prescription/detail")
    Object getPrescriptionDetail(@RequestParam("doctorId") Long doctorId, @RequestParam("patientId") Long patientId,
                                 @RequestParam("recommendId") Long recommendId) throws BusinessException;


    @PostMapping("/inner/health/prescription/updateHealthPrescriptionPrice")
    void updateHealthPrescriptionPrice(@RequestParam("skuId") Long skuId, @RequestParam("price") Integer price);

    @GetMapping("/inner/recom/cms/getDrModifyPrescriptionRecomLog")
    DrModifyPrescriptionRecomLogVO getDrModifyPrescriptionRecomLog(@RequestParam("recomId") Long recomId, @RequestParam("prescriptionId") Long prescriptionId);

    /**
     * 获取活动分页列表
     *
     * @param activityInfoDTO
     * @return
     */
    @GetMapping("/inner/activity/getActivityInfoPage")
    PageVO<ActivityInfoBO> getActivityInfoPage(ActivityInfoDTO activityInfoDTO);

    @ApiOperation(value = "根据处方笺获取活动记录信息")
    @GetMapping("/inner/activity/info")
    ActivityRecordBO getActivityRecordInfo(@RequestParam("serialNumber") String serialNumber);


    @ApiOperation("保存处方关联表")
    @PostMapping("/inner/prescription-business-relation/saveList")
    Void saveList(@RequestBody List<PrescriptionBusinessRelationRequest> relationRequests);


    @ApiOperation("查询处方关联表")
    @PostMapping("/inner/prescription-business-relation/selectByPrescriptionBusinessRelationRequest")
    List<PrescriptionBusinessRelationResponse> selectByPrescriptionBusinessRelationRequest(@RequestBody PrescriptionBusinessRelationRequest relationRequests);


    @ApiOperation("通过BusinessCode更新")
    @PostMapping("/inner/prescription-business-relation/updateByBusinessCode")
    Void updateByBusinessCode(@RequestBody List<PrescriptionBusinessRelationRequest> relationRequests);


    @ApiOperation("通过BusinessCode删除")
    @PostMapping("/inner/prescription-business-relation/deleteByBusinessCode")
    Void deleteByBusinessCode(@RequestParam("businessCode") String businessCode);

    @PostMapping("/inner/main/prescription/getByInstantIds")
    @ApiOperation(value = "获取处方状态", httpMethod = "POST")
    Result<Map<Long, PrescriptionSimpleInstanceBO>> getByInstantIds(@RequestBody List<Long> instanceIdList);

    @ApiOperation("获取推荐处方排序")
    @PostMapping("/inner/prescription/recommended/sort")
    Result<Integer> getRecommendedPrescriptionSort(@RequestBody @Valid QueryRecommendPrescriptionSortReq queryRecommendPrescriptionSortReq);

    @ApiOperation("获取推荐处方排序")
    @GetMapping("/inner/diagnosis/searchDiagnosis")
    Result<PageResult<Diagnosis>> searchDiagnosis(@RequestParam("keyword") String keyword, @RequestParam("chineseMedicine") Integer chineseMedicine, @RequestParam("pageNo") Integer pageNo, @RequestParam("pageSize") Integer pageSize);

    @GetMapping("/inner/recommend/getPrescriptionDoctorSelfSetFee")
    Result<BigDecimal> getPrescriptionDoctorSelfSetFee(@RequestParam("recomId") Long recomId);

}
