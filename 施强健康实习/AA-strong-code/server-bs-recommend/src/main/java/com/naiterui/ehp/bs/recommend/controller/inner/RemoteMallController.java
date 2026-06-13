package com.naiterui.ehp.bs.recommend.controller.inner;

import com.drstrong.health.common.enums.ImAdminEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.CompensationPrescriptionPolicyRequest;
import com.drstrong.health.common.request.prescription.MallPrescriptionReq;
import com.drstrong.health.common.request.prescription.MallTreatmentPlanReq;
import com.drstrong.health.common.response.prescription.MallPrescriptionResponse;
import com.drstrong.health.common.vo.prescription.TreatmentPlanFeeInfo;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionDTO;
import com.naiterui.ehp.bp.bo.recommend.DiagnosisBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomDetailBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomInfo;
import com.naiterui.ehp.bs.recommend.controller.request.QueryRecommendDetailRequest;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomInfoDao;
import com.naiterui.ehp.bs.recommend.dto.MallPrescriptionBaseInfoDTO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceMedicationPolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceServicePolicyService;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomDetailVO;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomInfoVO;
import com.naiterui.ehp.bs.recommend.vo.mall.RecommendDetailVO;
import io.swagger.annotations.Api;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @Author zkp
 * @Date 2022/8/1 20:31
 **/
@Api(tags = "处方服务提供给商城远程接口")
@RequestMapping("inner/recommend/")
@RestController
public class RemoteMallController {


    @Autowired
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Autowired
    private IPrescriptionService prescriptionService;

    @Autowired
    private IHealthPrescriptionService healthPrescriptionService;

    @Autowired
    private IRecomService recomService;

    @Autowired
    private IDrDiagnosisService diagnosisService;

    @Autowired
    private IRecomDetailService recomDetailService;

    @Resource
    private IPrescriptionInstanceServicePolicyService prescriptionInstanceServicePolicyService;

    @Autowired
    private IMedicationRecomInfoDao medicationRecomInfoDao;

    @Autowired
    private IPrescriptionInstanceMedicationPolicyService prescriptionInstanceMedicationPolicyService;

    @Resource
    private com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService iPrescriptionService;

    @PostMapping("/treatmentPlanFeeInfo")
    public List<TreatmentPlanFeeInfo> getTreatmentPlanFeeInfo(@RequestBody List<String> instanceSnList) {
        return prescriptionInstanceServicePolicyService.getTreatmentPlanFeeInfo(instanceSnList);
    }

    /**
     * 获取处方医生自设费用
     *
     * @param recomId
     * @return 单位: 元
     */
    @GetMapping("/getPrescriptionDoctorSelfSetFee")
    public Result<BigDecimal> getPrescriptionDoctorSelfSetFee(@RequestParam("recomId") Long recomId) {
        return Result.success(prescriptionInstanceServicePolicyService.getPrescriptionDoctorSelfSetFee(recomId));
    }

    @PostMapping("/getInstanceSnByDoctorId")
    public List<String> getInstanceSnByDoctorId(@RequestBody List<Long> doctorIds) {
        return prescriptionInstanceServicePolicyService.getInstanceSnByDoctorId(doctorIds);
    }

    /**
     * 订单服务获取治疗方案商品详情信息
     *
     * @param mallPrescriptionReqList
     * @return
     */
    @PostMapping("/treatmentPlanInfo")
    public MallPrescriptionResponse getTreatmentPlanInfo(@RequestBody List<MallPrescriptionReq> mallPrescriptionReqList) {
        return iPrescriptionService.getTreatmentPlanInfo(mallPrescriptionReqList, null);
    }

    /**
     * 订单服务获取治疗方案商品详情信息
     *
     * @param mallPrescriptionReqList
     * @return
     */
    @PostMapping("/treatmentPlanInfo/v2")
    public MallPrescriptionResponse getTreatmentPlanInfoV2(@RequestBody MallTreatmentPlanReq mallPrescriptionReqList) {
        return iPrescriptionService.getTreatmentPlanInfo(mallPrescriptionReqList.getMallPrescriptionReqList(), mallPrescriptionReqList.getUcDoctorId());
    }

    /**
     * 订单服务获取处方商品详情信息
     *
     * @param mallPrescriptionReqList
     * @return
     */
    @PostMapping("/detailInfo/list")
    public MallPrescriptionResponse getPrescriptionDetailInfo(@RequestBody List<MallPrescriptionReq> mallPrescriptionReqList) {
        return iPrescriptionService.getPrescriptionDetailInfo(mallPrescriptionReqList, true);
    }

    /**
     * 订单服务获取处方商品详情信息
     *
     * @param mallPrescriptionReqList
     * @return
     */
    @PostMapping("/detailInfo/list/v2")
    public MallPrescriptionResponse getPrescriptionDetailInfoV2(@RequestBody List<MallPrescriptionReq> mallPrescriptionReqList) {
        return iPrescriptionService.getPrescriptionDetailInfo(mallPrescriptionReqList, false);
    }

    @PostMapping("/Chinese-prescription/list")
    public List<MallPrescriptionDTO> getChinesePrescription(@RequestBody Set<Long> ids) {
        return prescriptionRecommendService.getChinesePrescriptionByIds(ids);
    }

    @PostMapping("/western-prescription/list")
    public List<MallPrescriptionDTO> getHealthPrescription(@RequestBody Set<Long> ids) {
        return prescriptionRecommendService.getWesternPrescriptionByIds(ids);
    }

    @PostMapping("/health-prescription/list")
    public List<MallPrescriptionDTO> getMallHealthPrescription(@RequestBody Set<Long> ids) {
        return healthPrescriptionService.getMallHealthPrescriptionList(ids);
    }


    @PostMapping("/prescription/base-info")
    @ResponseBody
    public List<MallPrescriptionBaseInfoDTO> getPrescriptionBaseInfo(@RequestBody List<String> serialNumbers){
        return prescriptionService.getPrescriptionBaseInfo(serialNumbers);
    }

    @PostMapping("/query/base-info")
    public List<MallPrescriptionBaseInfoDTO> queryRecommendBaseInfo(@RequestBody QueryRecommendDetailRequest queryRecommendBaseRequest){
        return prescriptionService.queryRecommendBaseInfo(queryRecommendBaseRequest);
    }

    @PostMapping("/list")
    public List<MedicationRecomBO> getRecomList(@RequestParam("recomIds") String recomIds){
        if (StringUtils.isBlank(recomIds)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        Set<Long> recomIdSet = new HashSet<>(StringUtil.convertLongStr2List(recomIds, ","));
        return this.recomService.getMedicationRecomByIds(recomIdSet);
    }

    @PostMapping("/diagnosis/findByRecommendId")
    public List<DiagnosisBO> findByRecommendId(@RequestParam("recommendId") Long recommendId) {
        return this.diagnosisService.findByRecommendId(recommendId);
    }

    @PostMapping("/recomdetail")
    public List<MedicationRecomDetailBO> getRecomDetailList(@RequestParam("recomIds") String recomIds){
        
        if (StringUtils.isBlank(recomIds)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        Set<Long> recomIdSet = new HashSet<>(StringUtil.convertLongStr2List(recomIds, ","));
        List<MedicationRecomDetailVO> recomVOList = this.recomDetailService.getDetailsByRecomIds(recomIdSet);
        List<MedicationRecomDetailBO> recomDetailBOList = new ArrayList<>();
        BeanUtil.copyList(recomVOList, recomDetailBOList, MedicationRecomDetailBO.class);
        return recomDetailBOList;
    }

    @RequestMapping("/getRecomInfo")
    public MedicationRecomInfoVO getRecomInfo(@RequestParam("recomId")Long recomId){
        if (null == recomId) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        DrMedicationRecomInfo recomInfo = this.medicationRecomInfoDao.getRecomInfoByRecomId(recomId);
        MedicationRecomInfoVO medicationRecomInfoVO = new MedicationRecomInfoVO();
        BeanUtils.copyProperties(recomInfo,medicationRecomInfoVO);
        return medicationRecomInfoVO;
    }

    /**
     * 根据处方ID查询处方详情
     * <p/> 包含中西药处方、健康辅助方
     *
     * @author liuqiuyi
     * @date 2023/8/25 17:34
     */
    @PostMapping("/detail/ids")
    public RecommendDetailVO queryRecommendDetailByIds(@RequestBody QueryRecommendDetailRequest queryRecommendDetailRequest) {
        return prescriptionService.queryRecommendDetailByIds(queryRecommendDetailRequest);
    }

    /**
     * 修复未购处方的政策费用数据
     * 【新收入模式上线后即可废弃】
     * @param prescriptionSn
     * @return
     */
    @PostMapping("/repairNoBuyMedicinePolicy")
    public void repairNoBuyMedicinePolicy(@RequestParam(value = "prescriptionSn", required = false) String prescriptionSn) {
        prescriptionService.repairNoBuyMedicinePolicy(prescriptionSn);
    }

    /**
     * 补偿接口：补偿处方政策关联值
     * @param request
     * @return
     */
    @PostMapping("/compensationPrescriptionPolicy")
    public String compensationPrescriptionPolicy(@RequestBody CompensationPrescriptionPolicyRequest request) {
        prescriptionInstanceMedicationPolicyService.compensationPrescriptionPolicy(request);
        return "success";
    }
}
