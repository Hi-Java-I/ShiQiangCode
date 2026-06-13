package com.naiterui.ehp.bs.recommend.remote;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;
import com.drstrong.health.common.request.prescription.AddPrescriptionOperationLogRequest;
import com.drstrong.health.common.request.prescription.SaveOrUpdateEffectiveRateRequest;
import com.naiterui.ehp.bp.bo.b2c.cms.ProductBO;
import com.naiterui.ehp.bp.bo.hospital.HospitalVO;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityTemplateBO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.Set;


@FeignClient(name = ServiceNameConstants.CMS, configuration = FeignConfiguration.class)
public interface ICmsFeignClient {

    /**
     * 获取推荐方活动标签
     *
     * @param ids
     * @return
     */
    @Deprecated
    @GetMapping(value = "inner/recom/activity/getActivityLabel")
    Map<Long, Integer> getActivityLabel(@RequestParam("ids") Set<Long> ids);


    /**
     * 根据id查询会出现id冲突的情况，可能导致获取不到理想中的结果，推荐使用下面的方法，根据处方编号获取
     * @see ICmsFeignClient#getPrescriptionEffectivenessRateByPrescriptionSn(java.util.Set)
     */
    @Deprecated
    @ApiOperation("有效率查询 by 处方模版ID")
    @PostMapping("/inner/data-analyse/effectiveness/selectPrescriptionEffectivenessDTORateByPrescriptionRecomId")
    List<PrescriptionEffectivenessDTO> selectPrescriptionEffectivenessDTORateByPrescriptionRecomId(@RequestBody Set<Long> prescriptionRecomId);

    /**
     * 获取健康辅助方售后状态
     *
     * @param healthPrescriptionIds
     * @return {@link Map}<{@link Long}, {@link Integer}>
     */
    @Deprecated
    @GetMapping(value = "inner/recom/getHealthPrescriptionPostSaleStatusInfo")
    Map<Long, Integer> getHealthPrescriptionPostSaleStatusInfo(@RequestParam("ids") List<Long> healthPrescriptionIds);

    /**
     * spu列表
     *已迁移到商品服务
     * @param ids
     * @return
     */
    @Deprecated
    @GetMapping(value = "inner/recom/getProductList")
    List<ProductBO> getProductListByIds(@RequestParam("ids") Set<Long> ids);

    @Deprecated
    @GetMapping("/inner/recom/templateInfo")
    ActivityTemplateBO getActivityTemplateInfoById(@RequestParam("activityTemplateId") Long activityTemplateId);

    @Deprecated
    @GetMapping("/inner/recom/getValidActivityList")
    List<ActivityTemplateBO> getValidActivityList(@RequestParam("activityType") Integer activityType);

    @Deprecated
    @GetMapping(value = "inner/recom/getActivityTemplateId")
    Long getActivityId(@RequestParam("prescriptionId") Long prescriptionId);

    @Deprecated
    @GetMapping(value = "inner/recom/getSurveyCount")
    Integer getSurveyCount(@RequestParam("recomId") Long recomId, @RequestParam("onLine") Integer onLine);

    @ApiOperation("有效率查询 by 处方编号")
    @PostMapping("/inner/data-analyse/effectiveness/getPrescriptionEffectivenessRateByPrescriptionSn")
    List<PrescriptionEffectivenessDTO> getPrescriptionEffectivenessRateByPrescriptionSn(@RequestBody Set<String> prescriptionSnList);

    @ApiOperation("记录推荐处方操作日志")
    @PostMapping("inner/recom/addOperationLog")
    void addOperationLog(@RequestBody AddPrescriptionOperationLogRequest request);

    @ApiOperation("保存有效率")
    @PostMapping("inner/recom/saveOrUpdateEffectiveRate")
    void saveOrUpdateEffectiveRate(@RequestBody SaveOrUpdateEffectiveRateRequest request);

    @ApiOperation("更新有效率")
    @PostMapping("/inner/recom/updateEffectiveRate")
    void updateEffectiveRate(@RequestParam("prescriptionSn") String prescriptionSn, @RequestParam("insertFlag") Boolean insertFlag);

    @GetMapping("/inner/hospital/get/id")
    HospitalVO queryById(@RequestParam("id") Long id);
}
