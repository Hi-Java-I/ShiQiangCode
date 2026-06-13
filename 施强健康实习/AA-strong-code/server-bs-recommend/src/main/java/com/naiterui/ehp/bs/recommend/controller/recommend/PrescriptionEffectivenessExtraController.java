package com.naiterui.ehp.bs.recommend.controller.recommend;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.dto.DetermineEffectivenessDTO;
import com.naiterui.ehp.bs.recommend.service.AdsHuihuiEffectResultStatService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomService;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionEffectivenessExtraService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

@RestController
@RequestMapping("/recommend/prescription/effectiveness/extra")
public class PrescriptionEffectivenessExtraController {

    @Resource
    private IPrescriptionEffectivenessExtraService prescriptionEffectivenessExtraService;

    @Resource
    private IDrMedicationRecomService drMedicationRecomService;

    @Resource
    private AdsHuihuiEffectResultStatService adsHuihuiEffectResultStatService;

    /**
     * 系统判定测试接口
     *
     * @param recomId
     */
    @PostMapping("/doSystemDetermining")
    public void doSystemDetermining(@RequestParam("recomId") Long recomId) {
        MedicationRecom recom = drMedicationRecomService.getById(recomId);
        prescriptionEffectivenessExtraService.doSystemDeterminingExtraSave(recom);
    }

    /**
     * 修改系统判定测试接口
     *
     * @param dto
     */
    @PostMapping("/updateEffectivenessExtra")
    public void updateEffectivenessExtra(@RequestBody DetermineEffectivenessDTO dto) {
        prescriptionEffectivenessExtraService.updateEffectivenessExtra(dto, UserUtil.getUserId(), UserUtil.getRole());
    }

    /**
     * 保存或更新系统判定测试接口
     *
     * @param serialNumber
     * @param determineResult
     */
    @PostMapping("/saveOrUpdateEffectivenessExtra")
    public void saveOrUpdateEffectivenessExtra(@RequestParam("serialNumber") String serialNumber, @RequestParam("determineResult") Integer determineResult) {
        prescriptionEffectivenessExtraService.saveOrUpdateEffectivenessExtra(serialNumber, determineResult, UserUtil.getUserId(), UserUtil.getRole());
    }

    /**
     * 删除处方有效性额外信息
     *
     * @param serialNumber
     */
    @PostMapping("/removePrescriptionEffectivenessExtra")
    public void removePrescriptionEffectivenessExtra(@RequestParam("serialNumber") String serialNumber) {
        prescriptionEffectivenessExtraService.removePrescriptionEffectivenessExtra(serialNumber);
    }

    /**
     * 有效率1.0 数据处理接口
     * prescription_effectiveness 处理历史数据
     *
     * @param batchSize
     * @param startId
     * @param endId
     * @return
     */
    @PostMapping("/dealHistory")
    public Result dealHistory(@RequestParam("batchSize") int batchSize, @RequestParam("startId") Long startId, @RequestParam("endId") Long endId) {
        prescriptionEffectivenessExtraService.dealHistory(batchSize, startId, endId);
        return Result.success();
    }

    /**
     * 有效率1.0 数据补偿处理接口
     *
     * @param batchSize
     * @return
     */
    @PostMapping("/dealHistoryV2")
    public Result dealHistory(@RequestParam("batchSize") int batchSize) {
        prescriptionEffectivenessExtraService.dealHistoryV2(batchSize);
        return Result.success();
    }


    /**
     * 修复历史数据
     *
     * @param batchSize
     * @return
     */
    @PostMapping("/repairHistory")
    public Result repairHistory(@RequestParam("batchSize") int batchSize) {
        prescriptionEffectivenessExtraService.repairHistory(batchSize);
        return Result.success();
    }
    /**
     * 数据补偿接口，此接口不能用来处理时间较远的历史数据
     *
     * @param batchSize
     * @param startTime
     * @param endTime
     * @return
     */
    @PostMapping("/dealCompensationData")
    public Result dealCompensationData(@RequestParam("batchSize") int batchSize, @RequestParam("startTime") Date startTime, @RequestParam("endTime") Date endTime) {
        prescriptionEffectivenessExtraService.dealCompensationData(batchSize, startTime, endTime);
        return Result.success();
    }

    @PostMapping("/combination/effective")
    public Map<String, EffectiveRateVO> combinationEffective() {
        Map<String, List<String>> prescriptionSkuMap = new HashMap<>();
        List<String> skuCodes1 = new ArrayList<>();
        skuCodes1.add("M24040702551-2");
        skuCodes1.add("M24040701556-3");
        List<String> skuCodes2 = new ArrayList<>();
        skuCodes2.add("M24040702551-4");
        skuCodes2.add("M24040701556-5");
        prescriptionSkuMap.put("TJ250212170917", skuCodes1);
        prescriptionSkuMap.put("TJ250212170916", skuCodes2);
        List<DiagnosisVO> diagnosisVOList = new ArrayList<>();
        diagnosisVOList.add(new DiagnosisVO(31375L, "脾疝", "脾疝", "脾疝", 1));
        return adsHuihuiEffectResultStatService.selectBatchDiagnosisToRecommendEffectiveRate(prescriptionSkuMap, diagnosisVOList);
    }

    @PostMapping("combination/effective/v2")
    public EffectiveRateVO combinationEffectiveV2() {
        List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOS = new ArrayList<>();
        List<PrescriptionVO> prescriptionVOList = new ArrayList<>();
        PrescriptionRecommendedDetailVO.RecommendedDetailVO recommendedDetailVO = new PrescriptionRecommendedDetailVO.RecommendedDetailVO();
        recommendedDetailVO.setSkuCode("M24040702551-2");
        recommendedDetailVO.setProductType(1);
        recommendedDetailVOS.add(recommendedDetailVO);
        PrescriptionRecommendedDetailVO.RecommendedDetailVO recommendedDetailVO1 = new PrescriptionRecommendedDetailVO.RecommendedDetailVO();
        recommendedDetailVO1.setSkuCode("M24040702551-3");
        recommendedDetailVO1.setProductType(1);
        recommendedDetailVOS.add(recommendedDetailVO1);
        return adsHuihuiEffectResultStatService.selectRecommendEffectiveRate("TJ250212170917", recommendedDetailVOS, prescriptionVOList);
    }


    @PostMapping("patient/effective")
    public EffectiveRateVO patientEffective() {
        Map<String, List<String>> prescriptionSkuMap = new HashMap<>();
        List<String> skuCodes1 = new ArrayList<>();
        skuCodes1.add("M24040702551-2");
        skuCodes1.add("M24040701556-3");
        List<String> skuCodes2 = new ArrayList<>();
        skuCodes2.add("M24040702551-4");
        List<DiagnosisVO> diagnosisVOS = new ArrayList<>();
        DiagnosisVO diagnosisVO = new DiagnosisVO();
        diagnosisVO.setId(31375L);
        diagnosisVO.setDiagnosisType(1);
        diagnosisVOS.add(diagnosisVO);
        return adsHuihuiEffectResultStatService.selectDiagnosisToRecommendEffectiveRate("L002325021900003",skuCodes1,diagnosisVOS);
    }


}
