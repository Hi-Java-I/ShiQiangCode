package com.naiterui.ehp.bs.cms.modules.inner.controller;

import com.drstrong.health.common.request.prescription.AddPrescriptionOperationLogRequest;
import com.drstrong.health.common.request.prescription.SaveOrUpdateEffectiveRateRequest;
import com.drstrong.health.common.utils.BeanMapper;
import com.naiterui.ehp.bp.bo.b2c.cms.ProductBO;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityTemplateBO;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplate;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.modules.activity.service.ActivityTemplateService;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityTemplateVO;
import com.naiterui.ehp.bs.cms.modules.bigData.service.BigDataService;
import com.naiterui.ehp.bs.cms.modules.mall.service.IPostSaleOrderService;
import com.naiterui.ehp.bs.cms.modules.prescription.service.IPrescriptionService;
import com.naiterui.ehp.bs.cms.modules.recommend.request.UpdateEffectiveRateRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionOperationLogService;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomService;
import com.naiterui.ehp.bs.cms.modules.survey.service.ISurveyService;
import com.naiterui.ehp.bs.cms.modules.survey.vo.GaugaParamVO;
import com.naiterui.ehp.bs.cms.modules.wms.service.IProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RequestMapping("inner/recom/")
@RestController
@Slf4j
public class InnerRecomController {

    @Autowired
    private ActivityTemplateService activityTemplateService;
    @Autowired
    private IProductService productService;
    @Autowired
    private ISurveyService surveyService;
    @Autowired
    private IPostSaleOrderService postSaleOrderService;

    @Resource
    private IPrescriptionRecomService prescriptionRecomService;

    @Resource
    private IPrescriptionOperationLogService prescriptionOperationLogService;

    @Resource
    private BigDataService bigDataService;

    @Resource
    private IPrescriptionService prescriptionService;

    @Deprecated
    @GetMapping("/activity/getActivityLabel")
    public ResponseVO<Map<Long, Integer>> getActivityLabel(@RequestParam("ids") Set<Long> ids) {
        return PublicService.returnResponseVO(activityTemplateService.getActivityLabel(ids));
    }


    @PostMapping("/initPrescriptionSn")
    public ResponseVO initPrescriptionSn() {
        prescriptionRecomService.initPrescriptionSn();
        return PublicService.returnResponseVO();
    }


    @GetMapping("/getHealthPrescriptionPostSaleStatusInfo")
    public ResponseVO<Map<Long, Integer>> getHealthPrescriptionPostSaleStatusInfo(@RequestParam("ids") List<Long> healthPrescriptionIds) {
        return PublicService.returnResponseVO(postSaleOrderService.getHealthPrescriptionPostSaleStatusInfo(healthPrescriptionIds));
    }

    @Deprecated
    @GetMapping("/getProductList")
    public ResponseVO<List<ProductBO>> getProductListByIds(@RequestParam("ids") Set<Long> ids) {
        return PublicService.returnResponseVO(productService.getProductListByIds(ids));
    }

    /**
     * 查询当前有效的活动列表
     *
     * @param activityType
     * @return
     */
    @Deprecated
    @GetMapping("/getValidActivityList")
    public ResponseVO<List<ActivityTemplateBO>> getValidActivityList(@RequestParam("activityType") Integer activityType) {
        List<ActivityTemplateVO> list = activityTemplateService.getValidActivityList(activityType);
        return PublicService.returnResponseVO(BeanMapper.mapList(list, ActivityTemplateVO.class, ActivityTemplateBO.class));
    }

    /**
     * 根据id查询模板基本信息
     *
     * @param activityTemplateId
     * @return
     */
    @Deprecated
    @GetMapping("/templateInfo")
    public ResponseVO<ActivityTemplateBO> getActivityTemplateInfoById(@RequestParam("activityTemplateId") Long activityTemplateId) {
        return PublicService.returnResponseVO(activityTemplateService.getActivityTemplateInfoById(activityTemplateId));
    }

    /**
     * 根据推荐方id查询所在活动id
     *
     * @param
     * @return
     */
    @Deprecated
    @GetMapping("/getActivityTemplateId")
    public ResponseVO<Long> getActivityTemplateId(@RequestParam("prescriptionId") Long prescriptionId) {
        return PublicService.returnResponseVO(activityTemplateService.getActivityTemplateId(prescriptionId));
    }

    @PostMapping("/addOperationLog")
    public ResponseVO<Void> addOperationLog(@RequestBody AddPrescriptionOperationLogRequest request) {
        log.info("/addOperationLog param={}", request);
        prescriptionOperationLogService.addOperationLogAsync(request.getBusinessId(), request.getBusinessType(), request.getCreatedBy(), request.getOperateType(), request.getOperateAction(), 3000L);
        return PublicService.returnResponseVO();
    }

    @PostMapping("/saveOrUpdateEffectiveRate")
    public ResponseVO<Void> saveOrUpdateEffectiveRate(@RequestBody SaveOrUpdateEffectiveRateRequest saveOrUpdateEffectiveRateRequest) {
        log.info("/saveOrUpdateEffectiveRate param={}", saveOrUpdateEffectiveRateRequest);
        UpdateEffectiveRateRequest updateEffectiveRateRequest = BeanMapper.map(saveOrUpdateEffectiveRateRequest, UpdateEffectiveRateRequest.class);
        bigDataService.updateEffectiveRate(updateEffectiveRateRequest);
        return PublicService.returnResponseVO();
    }

    @PostMapping("/getActivityTemplateById")
    public ResponseVO<ActivityTemplate> getActivityTemplateById(@RequestParam("id") Long id) {
        return PublicService.returnResponseVO(activityTemplateService.getActivityTemplateById(id));
    }

    /**
     * 查询处方量表是否发送
     *
     * @param recomId
     * @param onLine
     * @return
     */
    @Deprecated
    @GetMapping("/getSurveyCount")
    public ResponseVO<Integer> getSurveyCount(@RequestParam("recomId") Long recomId, @RequestParam("onLine") Integer onLine) {
        GaugaParamVO gaugaParamVO = new GaugaParamVO();
        gaugaParamVO.setRecomId(recomId);
        gaugaParamVO.setOnLine(onLine);
        return PublicService.returnResponseVO((Integer) surveyService.getGaugeList(gaugaParamVO).size());
    }

    @GetMapping("/updateEffectiveRate")
    public ResponseVO<Void> updateEffectiveRate(@RequestParam("prescriptionSn") String prescriptionSn, @RequestParam("insertFlag") Boolean insertFlag) {
        prescriptionService.updateEffectiveRate(prescriptionSn, insertFlag);
        return PublicService.returnResponseVO();
    }
}
