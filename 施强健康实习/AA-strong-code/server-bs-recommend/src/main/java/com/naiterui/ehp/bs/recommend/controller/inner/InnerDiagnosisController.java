package com.naiterui.ehp.bs.recommend.controller.inner;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.prescription.ChineseDiagnosisDTO;
import com.drstrong.health.common.dto.prescription.DrStandardDiagnosisDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.ConvertDiagnosisDataVO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.ehp.bp.bo.recommend.DiagnosisBO;
import com.naiterui.ehp.bp.bo.recommend.PatientInfoAndDiagnosisBO;
import com.naiterui.ehp.bp.bo.recommend.RecomDiagnosisBO;
import com.naiterui.ehp.bp.bo.recommend.RecomDiagnosisParamBO;
import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.DrStandardDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.dto.MedicationDiagnosisDTO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IDrDiagnosisService;
import com.naiterui.ehp.bs.recommend.service.IDrHistoryDiagnosisService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomDiagnosisService;
import com.naiterui.ehp.bs.recommend.service.diagnosis.DiagnosisManageService;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisDTO;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.HistoryDiagnosisParam;
import com.naiterui.ehp.bs.recommend.vo.param.DiagnosisParamVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 诊断相关内部接口
 *
 * @since 2.14
 */
@RequestMapping("inner/diagnosis")
@Controller
@Slf4j
//@ApiIgnore
public class InnerDiagnosisController {
    private static final Logger LOGGER = LoggerFactory.getLogger(InnerDiagnosisController.class);

    @Autowired
    private IDrDiagnosisService diagnosisService;

    @Autowired
    private IDrHistoryDiagnosisService historyDiagnosisService;

    @Resource
    DiagnosisManageService diagnosisManageService;

    @Autowired
    private IDrMedicationRecomDiagnosisService drMedicationRecomDiagnosisService;

    /**
     * InnerDiagnosisController.getDiagnosisList()
     *
     * @param doctorId
     * @param diagnosis
     *
     * @return
     *
     * @throws Exception
     * @Date 2017年12月20日
     * @since 2.14
     */

    @RequestMapping("update")
    @ResponseBody
    public ResponseVO<List<DiagnosisBO>> getDiagnosisList(@RequestBody DiagnosisParamVO diagnosisParamVO) throws Exception {
        LOGGER.info("------medicationRecom getDiagnosisList param; diagnosisParamVO : {}", diagnosisParamVO);
        if (diagnosisParamVO == null || diagnosisParamVO.getDoctorId() == null) {
            LOGGER.info("更新临床诊断列表，医生ID为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        List<String> diagnosisList = diagnosisParamVO.getDiagnosis();
        if (CollectionUtils.isEmpty(diagnosisList)) {
            LOGGER.info("更新临床诊断列表，诊断信息为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        List<DiagnosisVO> diagnosisVOList = this.diagnosisService.updateCommonDiagnosis(diagnosisParamVO.getDoctorId(), diagnosisList);
        List<DiagnosisBO> diagnosisBOList = new ArrayList<>();
        BeanUtil.copyList(diagnosisVOList, diagnosisBOList, DiagnosisBO.class);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, diagnosisBOList);
    }


    /**
     * 获取非标准诊断
     *
     * @param recomDiagnosisParamBO
     *
     * @return
     *
     * @throws Exception
     */

    @RequestMapping("standard/list")
    @ResponseBody
    public ResponseVO<RecomDiagnosisBO> getStandardDiagnosisList(@RequestBody RecomDiagnosisParamBO recomDiagnosisParamBO) throws Exception {
        LOGGER.info("------medicationRecom getStandardDiagnosisList param; recomDiagnosisParamBO : {}", recomDiagnosisParamBO);
        if (recomDiagnosisParamBO == null || CollectionUtils.isEmpty(recomDiagnosisParamBO.getDiagnosis())) {
            LOGGER.info("临床诊断列表为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        RecomDiagnosisBO recomDiagnosisBO = this.diagnosisService.getStandardDiagnosis(recomDiagnosisParamBO.getDiagnosis());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, recomDiagnosisBO);
    }

    @PostMapping("findByNames")
    @ResponseBody
    public ResponseVO<List<DiagnosisBO>> getDiagnosisByNames(@RequestBody List<String> diagnosis) throws Exception {
        if (CollectionUtils.isEmpty(diagnosis)) {
            LOGGER.info("临床诊断列表为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        List<DiagnosisBO> diagnosisBOList = this.diagnosisService.getDiagnosisByNames(diagnosis);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, diagnosisBOList);
    }

    @PostMapping("findByNamesChinese")
    @ResponseBody
    public ResponseVO<List<DiagnosisBO>> getDiagnosisByNamesChinese(@RequestBody List<String> diagnosis) throws Exception {
        if (CollectionUtils.isEmpty(diagnosis)) {
            LOGGER.info("临床诊断列表为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        List<DiagnosisBO> diagnosisBOList = this.diagnosisService.getDiagnosisByNamesChinese(diagnosis);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, diagnosisBOList);
    }

    @PostMapping("gb21/findChineseDiagnosisByIds")
    @ResponseBody
    public ResponseVO<List<DiagnosisBO>> findChineseDiagnosisByIds(@RequestBody List<Long> ids) throws Exception {
        if (CollectionUtils.isEmpty(ids)) {
            LOGGER.info("临床诊断列表为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        List<DiagnosisBO> diagnosisBOList = this.diagnosisService.getChineseDiagnosisByIds(ids);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, diagnosisBOList);
    }


    @GetMapping("findByRecommendId")
    @ResponseBody
    public ResponseVO<List<DiagnosisBO>> findByRecommendId(Long recommendId) {
        List<DiagnosisBO> diagnosisBOList = this.diagnosisService.findByRecommendId(recommendId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, diagnosisBOList);
    }

    @GetMapping("findLastDiagnosisList")
    @ResponseBody
    public ResponseVO<List<DiagnosisBO>> findLastDiagnosisList(Long doctorId, Long patientId, Integer ifChinese) {
        List<DiagnosisBO> diagnosisBOList = this.diagnosisService.findLastDiagnosisList(doctorId,patientId,ifChinese);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, diagnosisBOList);
    }

    @GetMapping("findLastDiagnosisListPatientMerge")
    @ResponseBody
    public ResponseVO<List<DiagnosisBO>> findLastDiagnosisListPatientMerge(Long doctorId, Long ucPatientId, Integer ifChinese) {
        LOGGER.info("获取患者诊断参数：doctorId:{}, ucPatientId:{}, ifChinese:{}", doctorId, ucPatientId, ifChinese);
        List<DiagnosisBO> diagnosisBOList = this.diagnosisService.findLastDiagnosisListPatientMerge(doctorId,ucPatientId,ifChinese, null);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, diagnosisBOList);
    }

    @GetMapping("findLastDiagnosisListAndPatientInfo")
    @ResponseBody
    public ResponseVO<PatientInfoAndDiagnosisBO> findLastDiagnosisListAndPatientInfo(Long doctorId, Long ucPatientId, Integer ifChinese,
                                                                                     @RequestParam(value = "businessType", required = false) Integer businessType) {
        LOGGER.info("获取患者诊断和患者信息参数：doctorId:{}, ucPatientId:{}, ifChinese:{}, businessType:{}", doctorId, ucPatientId, ifChinese, businessType);
        PatientInfoAndDiagnosisBO patientInfoAndDiagnosisBO = this.diagnosisService.findLastDiagnosisListAndPatientInfo(doctorId, ucPatientId, ifChinese, businessType);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientInfoAndDiagnosisBO);
    }

    @GetMapping("findLastDiagnosisListAndPatientInfo/v2")
    @ResponseBody
    public ResponseVO<PatientInfoAndDiagnosisBO> findLastDiagnosisListAndPatientInfoV2(Long doctorId, Long ucPatientId, Integer ifChinese,
                                                                                       @RequestParam(value = "businessType", required = false) Integer businessType,
                                                                                       @RequestParam(value = "patientProfileId") Long patientProfileId) {
        LOGGER.info("获取患者诊断和患者信息参数：doctorId:{}, ucPatientId:{}, ifChinese:{}, businessType:{}, patientProfileId={}", doctorId, ucPatientId, ifChinese, businessType, patientProfileId);
        PatientInfoAndDiagnosisBO patientInfoAndDiagnosisBO = this.diagnosisService.findLastDiagnosisListAndPatientInfoV2(doctorId, ucPatientId, ifChinese, businessType, patientProfileId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientInfoAndDiagnosisBO);
    }

    @PostMapping("/history/save")
    @ResponseBody
    public ResponseVO<Void> saveHistoryDiagnosis(@RequestBody HistoryDiagnosisParam param) {
        LOGGER.info("保存历史诊断：param:{} ", param);

        // 医生端填写线下病历时，保存历史诊断信息
        if (AccountTypeEnum.isDoctor(param.getRole())) {
            historyDiagnosisService.saveDoctorHistoryDiagnosis(param);
            return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
        }

        List<DiagnosisDTO> westDiagnosis = param.getWestDiagnosis();
        List<DiagnosisDTO> chineseDiagnosis = param.getChineseDiagnosis();
        if (CollectionUtils.isNotEmpty(westDiagnosis)){
            historyDiagnosisService.saveDrHistoryDiagnosisByRole(param.getBusinessId(), westDiagnosis, MedicationRecom.RECOM_TYPE_WESTERN, param.getRole());
        }
        if (CollectionUtils.isNotEmpty(chineseDiagnosis)){
            historyDiagnosisService.saveDrHistoryDiagnosisByRole(param.getBusinessId(), chineseDiagnosis, MedicationRecom.RECOM_TYPE_CHINESE, param.getRole());
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 获取同一医生同一患者上次开方的用法用量
     * @param doctorId
     * @param patientId
     * @param recomType
     * @return
     */
    @GetMapping("findLastRecomUsage")
    @ResponseBody
    public ResponseVO<UsageBO> findLastRecomUsage(Long doctorId, Long patientId, Integer recomType) {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, this.diagnosisService.findLastRecomUsage(doctorId, patientId, recomType));
    }

    /**
     * 根据名称查询最新的西医诊断
     *
     * @author liuqiuyi
     * @date 2023/5/23 14:51
     */
    @PostMapping("/western/search")
    @ResponseBody
    public ResponseVO<Set<String>> findWesternDiagnosisByNames(@RequestBody Set<String> diagnosisNames) {
        return PublicService.returnResponseVO(diagnosisManageService.queryLatestWesternDiagnosisByNames(diagnosisNames));
    }

    /**
     * 根据id查询最新的西医诊断,返回值是一个 map
     *
     * @author liuqiuyi
     * @date 2023/5/23 14:55
     */
    @PostMapping("/western/search-by-id")
    @ResponseBody
    public ResponseVO<Map<String, Long>> findWesternDiagnosisByIds(@RequestBody Set<Long> diagnosisIds) {
        return PublicService.returnResponseVO(diagnosisManageService.queryLatestWesternDiagnosisByIds(diagnosisIds));
    }

    @ApiOperation("根据IDs 查询 病症表")
    @PostMapping("/selectDrStandardDiagnosisDTOByIds")
    @ResponseBody
    public ResponseVO<List<DrStandardDiagnosisDTO>> selectDrStandardDiagnosisDTOByIds(@RequestBody Set<Long> ids) {
        log.info("invoke selectDrStandardDiagnosisDTOByIds prams:{}", JSONObject.toJSONString(ids));
        return PublicService.returnResponseVO(diagnosisManageService.selectDrStandardDiagnosisDTOByIds(ids));
    }

    @ApiOperation("根据IDs 查询 中医病症表")
    @PostMapping("/selectChineseDiagnosisDTOByIds")
    @ResponseBody
    public ResponseVO<List<ChineseDiagnosisDTO>> selectChineseDiagnosisDTOByIds(@RequestBody Set<Long> ids) {
        log.info("invoke selectChineseDiagnosisDTOByIds prams:{}", JSONObject.toJSONString(ids));
        return PublicService.returnResponseVO(diagnosisManageService.selectChineseDiagnosisDTOByIds(ids));
    }

    @ApiOperation("【CMS】获取诊断")
    @GetMapping("/searchDiagnosis")
    @ResponseBody
    public Result<PageResult<Diagnosis>> searchDiagnosis(String keyword, Integer chineseMedicine, Integer pageNo, Integer pageSize) {
        return Result.success(diagnosisService.searchDiagnosis(keyword, chineseMedicine, new PageParamVO(pageNo, pageSize)));
    }

    @ApiOperation(value = "最近开方诊断信息")
    @GetMapping("/recentDiagnosisInfo")
    @ResponseBody
    public ResponseVO<Map<Date, List<com.drstrong.health.common.vo.recom.DiagnosisVO>>> recentDiagnosisInfo(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        log.info("最近一次开方诊断信息查询接口 recentDiagnosisInfo 请求参数; ucDoctorId={}, ucPatientId={}", ucDoctorId, ucPatientId);
        return PublicService.returnResponseVO(diagnosisService.recentDiagnosisInfo(ucDoctorId, ucPatientId));
    }

    @ApiOperation("根据诊断名称查询诊断id")
    @PostMapping("/selectIdByDiagnosisName")
    @ResponseBody
    public ResponseVO<Set<Long>> selectIdByDiagnosisName(@RequestParam("diagnosisName") String diagnosisName) {
        List<Long> longs = diagnosisManageService.selectIdByDiagnosisName(diagnosisName);
        return PublicService.returnResponseVO(new HashSet<>(longs));
    }

    @ApiOperation("根据处方号查询诊断")
    @PostMapping("/listDiagnosisBySerialNumber")
    @ResponseBody
    public Result<List<DrMedicationRecomDiagnosis>> listDiagnosisBySerialNumber(@RequestBody MedicationDiagnosisDTO medicationDiagnosisDTO) {
        if (Objects.isNull(medicationDiagnosisDTO)||CollectionUtils.isEmpty(medicationDiagnosisDTO.getInstanceSns())){
            return Result.success();
        }
        List<DrMedicationRecomDiagnosis> medicationRecomDiagnoses = drMedicationRecomDiagnosisService.listDiagnosisBySerialNumber(medicationDiagnosisDTO.getInstanceSns());
        return Result.success(medicationRecomDiagnoses);
    }

    @ApiOperation("根据诊断/证型名称查询所有诊断/证型")
    @PostMapping("/selectDiagnosisVOList")
    @ResponseBody
    public ResponseVO<List<com.drstrong.health.common.vo.recom.DiagnosisVO>> selectDiagnosisVOList(@RequestParam("searchKey") String searchKey) {
        return PublicService.returnResponseVO(diagnosisService.selectDiagnosisVOList(searchKey));
    }

    @ApiOperation("根据名称获取西医诊断")
    @PostMapping("/selectWesternDiagnosisByName")
    @ResponseBody
    public Result<List<DrStandardDiagnosisDTO>> selectWesternDiagnosisByName(@RequestBody Set<String> diagnosisNames) {
        List<DrStandardDiagnosis> drStandardDiagnoses = diagnosisService.queryLatestDiagnosisByName(diagnosisNames);
        List<DrStandardDiagnosisDTO> drStandardDiagnosisDTOS = cn.hutool.core.bean.BeanUtil.copyToList(drStandardDiagnoses, DrStandardDiagnosisDTO.class);
        return Result.success(drStandardDiagnosisDTOS);
    }

    @ApiOperation("转换诊断or证型数据")
    @GetMapping("/convertDiagnosisData")
    @ResponseBody
    public Result<Map<String, com.drstrong.health.common.vo.recom.DiagnosisVO>> convertDiagnosisData(@RequestBody ConvertDiagnosisDataVO convertDiagnosisDataVO) {
        return Result.success(diagnosisService.convertDiagnosisData(convertDiagnosisDataVO));
    }
}
