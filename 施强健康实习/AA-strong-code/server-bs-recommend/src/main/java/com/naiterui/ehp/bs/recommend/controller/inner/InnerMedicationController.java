package com.naiterui.ehp.bs.recommend.controller.inner;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.dto.recommend.WesternMedicationDrugCycleDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.recom.QueryEffectiveRecommendVO;
import com.drstrong.health.common.vo.recom.WesternMedicationDrugCycleVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomService;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.postsaleservice.MedicationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceMedicationPolicyService;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomDrugCycleVO;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomVO;
import com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("inner/postsale/medication/")
public class InnerMedicationController {

    @Autowired
    private MedicationService medicationService;
    @Autowired
    private IDrMedicationRecomService drMedicationRecomService;
    @Autowired
    private IPrescriptionInstanceMedicationPolicyService prescriptionInstanceMedicationPolicyService;

    @Resource
    IPrescriptionService prescriptionService;

    @GetMapping("/getMedicineDetails")
    public List<MedicineDetail> getMedicineDetails(@RequestParam Long recommendId) {
        List<MedicineDetail> medicineDetailList = medicationService.getMedicineDetails(recommendId);
        return medicineDetailList;
    }

    @GetMapping("/getPostsNum")
    public Integer getPostsNum(Long recommendId) {
        MedicationRecom medicineDetail = drMedicationRecomService.getMedicationRecomInfo(recommendId);
        if (medicineDetail == null) {
            return null;
        }
        return medicineDetail.getPostsNum();
    }

    @PostMapping("/initMedication")
    public ResponseVO<Void> initMedication(@RequestParam("startDate") String startDate, @RequestParam("endDate") String endDate){
        medicationService.initMedication(startDate, endDate);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 根据条件查询处方列表
     *
     * @author liuqiuyi
     * @date 2024/9/18 16:36
     */
    @PostMapping("/v2/list-by-ids")
    public Result<PageVO<MedicationRecomVO>> getListByPatientUserCenter(@RequestBody ListRecommendByParamDTO listRecommendByParamDTO) {
        log.info("根据条件查询处方列表的参数为：{}", JSONUtil.toJsonStr(listRecommendByParamDTO));
        PageVO<MedicationRecomVO> listByPatientUserCenter = prescriptionService.getListByPatientUserCenter(listRecommendByParamDTO);
        return Result.success(listByPatientUserCenter);
    }

    /**
     * 根据条件查询处方列表 不分页
     *
     * @param listRecommendByParamDTO
     * @return
     */
    @PostMapping("/v2/list-by-ids-list")
    public Result<List<MedicationRecomVO>> getListByPatientUserCenterList(@RequestBody ListRecommendByParamDTO listRecommendByParamDTO) {
        log.info("getListByPatientUserCenterList 根据条件查询处方列表的参数为：{}", JSONUtil.toJsonStr(listRecommendByParamDTO));
        List<MedicationRecomVO> listByPatientUserCenterList = prescriptionService.getListByPatientUserCenterList(listRecommendByParamDTO);
        return Result.success(listByPatientUserCenterList);
    }

    @PostMapping("/v3/list-by-ids")
    public Result<List<QueryEffectiveRecommendVO>> queryRecommendByIds(@RequestBody ListRecommendByParamDTO listRecommendByParamDTO) {
        List<QueryEffectiveRecommendVO> listByPatientUserCenter = prescriptionService.queryRecommendByIds(listRecommendByParamDTO);
        return Result.success(listByPatientUserCenter);
    }

    /**
     * 根据处方笺编号查询处方
     *
     * @param serialNumbers
     * @return
     */
    @PostMapping("/getBySerialNumbers")
    public Result<List<MedicationRecom>> getBySerialNumbers(@RequestBody Set<String> serialNumbers) {
        List<MedicationRecom> medicationRecomList = drMedicationRecomService.getBySerialNumbers(serialNumbers);
        return Result.success(medicationRecomList);
    }

    /**
     * 根据处方笺编号查询用药周期等信息
     *
     * @param serialNumbers
     * @return
     */
    @PostMapping("/getMedicationDrugCycleBySerialNumbers")
    public Result<List<MedicationRecomDrugCycleVO>> getMedicationDrugCycleBySerialNumbers(@RequestBody List<String> serialNumbers) {
        List<MedicationRecomDrugCycleVO> medicationRecomList = drMedicationRecomService.getMedicationDrugCycleBySerialNumbers(serialNumbers);
        return Result.success(medicationRecomList);
    }

    /**
     * 西药，查询prescription_instance_medication_policy，根据serial_number+source_code+sku_code获取周期
     *
     * @return
     */
    @PostMapping("/getWesternMedicationDrugCycle")
    public Result<List<WesternMedicationDrugCycleVO>> getWesternMedicationDrugCycle(@RequestBody List<WesternMedicationDrugCycleDTO> cycleDTOList) {
        return Result.success(prescriptionInstanceMedicationPolicyService.getWesternMedicationDrugCycle(cycleDTOList));
    }
}
