package com.naiterui.ehp.bs.recommend.service.impl;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.drstrong.health.common.enums.DosageTypeEnum;
import com.drstrong.health.common.enums.PrescriptionBusinessTypeEnum;
import com.drstrong.health.common.enums.PrescriptionTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.recom.*;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.naiterui.common.redis.annotation.CacheLock;
import com.naiterui.common.redis.annotation.LockedComplexObject;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.DiagnosisBO;
import com.naiterui.ehp.bp.bo.recommend.chinese.MedicineDetailBO;
import com.naiterui.ehp.bp.constants.DelConstant;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bean.ChineseCustomGroup;
import com.naiterui.ehp.bs.recommend.bean.ChineseCustomPrescription;
import com.naiterui.ehp.bs.recommend.bean.ChineseCustomPrescriptionDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.ChineseDiagnosis;
import com.naiterui.ehp.bs.recommend.bo.RecordHospitalBO;
import com.naiterui.ehp.bs.recommend.constant.LockConstant;
import com.naiterui.ehp.bs.recommend.dao.IChineseCustomGroupDao;
import com.naiterui.ehp.bs.recommend.dao.IChineseCustomPrescriptionDao;
import com.naiterui.ehp.bs.recommend.dao.IChineseCustomPrescriptionDiagnosisDao;
import com.naiterui.ehp.bs.recommend.dao.IChineseDiagnosisDao;
import com.naiterui.ehp.bs.recommend.dto.ChineseMedicationDTO;
import com.naiterui.ehp.bs.recommend.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.ChineseCustomPrescriptionMapper;
import com.naiterui.ehp.bs.recommend.mapper.MedicationRecomMapper;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecommendMapper;
import com.naiterui.ehp.bs.recommend.remote.IB2cFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.service.IChineseCustomPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.IChineseMedicineConflictService;
import com.naiterui.ehp.bs.recommend.service.IDrDiagnosisService;
import com.naiterui.ehp.bs.recommend.util.BigDecimalUtil;
import com.naiterui.ehp.bs.recommend.util.VerifyPrescriptionUtil;
import com.naiterui.ehp.bs.recommend.vo.chinese.CMSChineseCustomPrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseCustomPrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseCustomPrescriptionDelVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseCustomPrescriptionQueryVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseCustomPrescriptionUpdateVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseCustomPrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseCustomPrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.sub.ChineseCustomPrescriptionSubVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.sub.DiagnosesVO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.CommonPrescriptonQueryVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ChineseCustomPrescriptionServiceImpl implements IChineseCustomPrescriptionService {

    private static final Integer pageSize = 1000;
    @Autowired
    private IChineseCustomPrescriptionDao chineseCustomPrescriptionDao;
    @Autowired
    private IDoctorFeignClient doctorFeignClient;
    @Autowired
    private IB2cFeignClient b2cFeignClient;
    @Autowired
    private IChineseMedicineConflictService chineseMedicineConflictService;
    @Autowired
    private IChineseCustomPrescriptionDiagnosisDao chineseCustomPrescriptionDiagnosisDao;
    @Autowired
    private MedicationRecomMapper medicationRecomMapper;
    @Autowired
    private PrescriptionRecommendMapper prescriptionRecommendMapper;
    @Autowired
    private IDrDiagnosisService diagnosisService;
    @Autowired
    private IChineseCustomGroupDao chineseCustomGroupDao;
    @Autowired
    private IChineseDiagnosisDao chineseDiagnosisDao;

    @Autowired
    private MallServicePlus mallServicePlus;

    @Resource
    private ChineseCustomPrescriptionMapper chineseCustomPrescriptionMapper;

    @Override
    @CacheLock(lockedPrefix = LockConstant.ADD_CHINESE_CUSTOM_PRESCRIPTION)
    @Transactional(rollbackFor = Exception.class)
    public ResponseVO<Boolean> add(@LockedComplexObject(field = "doctorId") ChineseCustomPrescriptionAddVO addVO) throws BusinessException {
        VerifyPrescriptionUtil.validatePriceAndSummation(addVO.getMedicineDetails(), addVO.getSummation());
        ChineseCustomPrescription customPrescription = chineseCustomPrescriptionDao.findByDoctorIdAndName(addVO.getDoctorId(), addVO.getName());
        if (customPrescription != null) {
            return PublicService.returnResponseVO(BusinessExceptionEnum.PRESCRIPTION_NAME_ALREADY_EXISTS.getCode(), BusinessExceptionEnum.PRESCRIPTION_NAME_ALREADY_EXISTS.getValue(), false);
        }
        //药材相冲提示
        List<MedicineDetail> medicineDetails = addVO.getMedicineDetails();
        chineseMedicineConflictService.chineseMedicineConflict(medicineDetails, "请修改处方");
        ChineseCustomPrescription prescription = new ChineseCustomPrescription();
        BeanUtils.copyProperties(addVO, prescription);
        if (CollectionUtils.isNotEmpty(addVO.getDiagnoses())) {
            prescription.setDiagnosis(JSONObject.toJSONString(addVO.getDiagnoses()));
            StringBuilder diagnosisKeyword = new StringBuilder();
            for (Diagnosis diagnosis : addVO.getDiagnoses()) {
                diagnosisKeyword.append(diagnosis.getName() + "，");
            }
            prescription.setDiagnosisKeyword(diagnosisKeyword.substring(0, diagnosisKeyword.length() - 1));
        } else {
            prescription.setDiagnosis("[]");
            prescription.setDiagnosisKeyword("");
        }
        if (prescription.getAdvice() == null) {
            prescription.setAdvice("");
        }
//        prescription.setUcDoctorId(addVO.getUcDoctorId());
        prescription.setMedicineDetail(JSONObject.toJSONString(addVO.getMedicineDetails()));
        prescription.setSummation(JSONObject.toJSONString(addVO.getSummation()));
        prescription.setUsageDosage(JSONObject.toJSONString(addVO.getUsage()));
        prescription.setConsultReminder(0);
        prescription.setPostsNum(addVO.getUsage().getPostsNum());
        BigDecimal prescriptionAmount = addVO.getSummation().getPrices().multiply(BigDecimal.valueOf(addVO.getUsage().getPostsNum())).setScale(2, BigDecimal.ROUND_HALF_UP);
        prescription.setPrescriptionAmount(BigDecimalUtil.Y2F(prescriptionAmount));
        Date nowDate = new Date();
        prescription.setCreatedAt(nowDate);
        prescription.setChangedAt(nowDate);
        prescription.setInvalid(0);
        prescription.setFrequency(0);
        //推荐方id
        prescription.setPrescriptionId(Optional.ofNullable(addVO.getPrescriptionId()).orElse(0L));
        chineseCustomPrescriptionDao.save(prescription);
        //保存常用方诊断
        saveChineseCustomPrescription(prescription, addVO.getDiagnoses());
        return PublicService.returnResponseVO(true);
    }

    private void saveChineseCustomPrescription(ChineseCustomPrescription prescription, List<Diagnosis> diagnoses) {
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            List<ChineseCustomPrescriptionDiagnosis> chineseCustomPrescriptionDiagnoses = new ArrayList<>();
            for (Diagnosis diagnosis : diagnoses) {
                ChineseCustomPrescriptionDiagnosis prescriptionDiagnosis = new ChineseCustomPrescriptionDiagnosis(prescription.getId(), diagnosis.getId(), diagnosis.getName(), prescription.getInvalid());
                chineseCustomPrescriptionDiagnoses.add(prescriptionDiagnosis);
            }
            medicationRecomMapper.insertChineseCustomPrescriptionDiagnosisBatch(chineseCustomPrescriptionDiagnoses);
        }
    }

    @Override
    @CacheLock(lockedPrefix = LockConstant.ADD_CHINESE_CUSTOM_PRESCRIPTION)
    @Transactional(rollbackFor = Exception.class)
    public ResponseVO<Boolean> update(@LockedComplexObject(field = "doctorId") ChineseCustomPrescriptionUpdateVO updateVO) throws BusinessException {
        VerifyPrescriptionUtil.validatePriceAndSummation(updateVO.getMedicineDetails(), updateVO.getSummation());
        ChineseCustomPrescription prescription = chineseCustomPrescriptionDao.get(updateVO.getId());
        if (prescription == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        ChineseCustomPrescription customPrescription = chineseCustomPrescriptionDao.findByDoctorIdAndName(updateVO.getDoctorId(), updateVO.getName());
        if (customPrescription != null && !customPrescription.getId().equals(updateVO.getId())) {
            return PublicService.returnResponseVO(BusinessExceptionEnum.PRESCRIPTION_NAME_ALREADY_EXISTS.getCode(), BusinessExceptionEnum.PRESCRIPTION_NAME_ALREADY_EXISTS.getValue(), false);
        }
        //药材相冲提示
        List<MedicineDetail> medicineDetails = updateVO.getMedicineDetails();
        chineseMedicineConflictService.chineseMedicineConflict(medicineDetails, "请修改处方");
        BeanUtils.copyProperties(updateVO, prescription);
        if (CollectionUtils.isNotEmpty(updateVO.getDiagnoses())) {
            prescription.setDiagnosis(JSONObject.toJSONString(updateVO.getDiagnoses()));
            StringBuilder diagnosisKeyword = new StringBuilder();
            for (Diagnosis diagnosis : updateVO.getDiagnoses()) {
                diagnosisKeyword.append(diagnosis.getName() + "，");
            }
            prescription.setDiagnosisKeyword(diagnosisKeyword.substring(0, diagnosisKeyword.length() - 1));
        } else {
            prescription.setDiagnosis("[]");
            prescription.setDiagnosisKeyword("");
        }
        if (prescription.getAdvice() == null) {
            prescription.setAdvice("");
        }
        //推荐方id
        prescription.setPrescriptionId(Optional.ofNullable(updateVO.getPrescriptionId()).orElse(0L));
        prescription.setMedicineDetail(JSONObject.toJSONString(updateVO.getMedicineDetails()));
        prescription.setSummation(JSONObject.toJSONString(updateVO.getSummation()));
        prescription.setUsageDosage(JSONObject.toJSONString(updateVO.getUsage()));
        prescription.setPostsNum(updateVO.getUsage().getPostsNum());
        BigDecimal prescriptionAmount = updateVO.getSummation().getPrices().multiply(BigDecimal.valueOf(updateVO.getUsage().getPostsNum())).setScale(2, BigDecimal.ROUND_HALF_UP);
        prescription.setPrescriptionAmount(BigDecimalUtil.Y2F(prescriptionAmount));
        prescription.setChangedAt(new Date());
        chineseCustomPrescriptionDao.update(prescription);
        //先删除老的常用方诊断
        chineseCustomPrescriptionDiagnosisDao.delByPrescriptionIdReal(prescription.getId());
        saveChineseCustomPrescription(prescription, updateVO.getDiagnoses());
        return PublicService.returnResponseVO(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseVO<Boolean> updateStatus(ChineseCustomPrescriptionDelVO delVO) throws BusinessException {
        ChineseCustomPrescription prescription = chineseCustomPrescriptionDao.get(delVO.getId());
        if (prescription == null || !prescription.getDoctorId().equals(delVO.getDoctorId())) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        prescription.setInvalid(1);
        prescription.setChangedAt(new Date());
        chineseCustomPrescriptionDao.update(prescription);
        chineseCustomPrescriptionDiagnosisDao.delByPrescriptionId(prescription.getId());
        return PublicService.returnResponseVO(true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveInitDiagnoses() {
        Long count = chineseCustomPrescriptionDao.getCount("from ChineseCustomPrescription");
        int size = (int) (count / pageSize);
        if (count % pageSize != 0) {
            size += 1;
        }
        int pageNo = 1;
        for (int i = 0; i < size; i++) {
            Page<ChineseCustomPrescription> page = chineseCustomPrescriptionDao.getPage(pageNo, pageSize);
            if (page.getTotalCount() > 0) {
                List<ChineseCustomPrescriptionDiagnosis> chineseCustomPrescriptionDiagnoses = new ArrayList<>();
                List<ChineseCustomPrescription> records = page.getResult();
                List<Long> idList = records.stream().map(ChineseCustomPrescription::getId).collect(Collectors.toList());
                List<ChineseCustomPrescriptionDiagnosis> chineseCustomPrescriptionDiagnosisList = prescriptionRecommendMapper.getChineseCustomPrescriptionDiagnosesByIdList(idList);
                Map<Long, List<ChineseCustomPrescriptionDiagnosis>> diagnosesMap = chineseCustomPrescriptionDiagnosisList
                        .stream().collect(Collectors.groupingBy(ChineseCustomPrescriptionDiagnosis::getPrescriptionId));
                for (ChineseCustomPrescription record : records) {
                    List<ChineseCustomPrescriptionDiagnosis> customPrescriptionDiagnoses = diagnosesMap.get(record.getId());
                    if (CollectionUtils.isEmpty(customPrescriptionDiagnoses)) {
                        List<Diagnosis> diagnoses = JSONObject.parseArray(record.getDiagnosis(), Diagnosis.class);
                        List<String> diagnosisStr = new ArrayList<>();
                        for (Diagnosis diagnosis : diagnoses) {
                            diagnosisStr.add(diagnosis.getName());
                        }
                        List<DiagnosisBO> diagnosisByNamesChinese = diagnosisService.getDiagnosisByNamesChinese(diagnosisStr);
                        for (DiagnosisBO diagnosis : diagnosisByNamesChinese) {
                            ChineseCustomPrescriptionDiagnosis prescriptionDiagnosis = new ChineseCustomPrescriptionDiagnosis(record.getId(), diagnosis.getId(), diagnosis.getName(), record.getInvalid());
                            chineseCustomPrescriptionDiagnoses.add(prescriptionDiagnosis);
                        }
                    }
                }
                if (CollectionUtils.isNotEmpty(chineseCustomPrescriptionDiagnoses)) {
                    medicationRecomMapper.insertChineseCustomPrescriptionDiagnosisBatch(chineseCustomPrescriptionDiagnoses);
                }
            }
            pageNo += 1;
        }
    }

    @Override
    public ResponseVO<List<ChineseCustomPrescriptionVO>> list(ChineseCustomPrescriptionQueryVO queryVO) {
        List<ChineseCustomPrescriptionVO> voList = new ArrayList<>();
        List<ChineseCustomPrescription> list = chineseCustomPrescriptionDao.list(queryVO.getDoctorId(), queryVO.getKeyword());
        Map<Long, List<ChineseCustomPrescription>> map = list.stream()
                .collect(Collectors.groupingBy(ChineseCustomPrescription::getGroupId, Collectors.toList()));
        if(CollectionUtils.isNotEmpty(list)){
            Set<Long> groupIds =  list.stream().map(ChineseCustomPrescription::getGroupId).collect(Collectors.toSet());
            List<ChineseCustomGroup> chineseCustomGroupList = chineseCustomGroupDao.listByGroupIds(groupIds);
            chineseCustomGroupList.forEach(s -> {
                ChineseCustomPrescriptionVO vo = new ChineseCustomPrescriptionVO();
                vo.setGroupName(s.getGroupName());
                List<ChineseCustomPrescriptionSubVO> subVOList = new ArrayList<>();
                List<ChineseCustomPrescription> chineseCustomPrescriptions = map.get(s.getId());
                for (ChineseCustomPrescription prescription : chineseCustomPrescriptions) {
                    ChineseCustomPrescriptionSubVO subVO = new ChineseCustomPrescriptionSubVO();
                    subVO.setId(prescription.getId());
                    subVO.setName(prescription.getName());
                    subVO.setDiagnoses(prescription.getDiagnosisKeyword());
                    //B2C获取药材详情已接入商城，此处无需再次调用商城查询
                    List<MedicineDetail> medicineDetails = getMedicineDetails(prescription);
                    subVO.setMedicineDetails(medicineDetails);
                    subVO.setDiagnosesList(getDiagnosisListByDiagnosisJsonString(prescription.getDiagnosis()));
                    subVOList.add(subVO);
                }
                vo.setPrescriptions(subVOList);
                voList.add(vo);
            });
        }
        return PublicService.returnResponseVO(voList);
    }

    @Override
    public PageResult<ChineseCustomPrescriptionSubVO> listV2(com.drstrong.health.common.vo.prescription.ChineseCustomPrescriptionQueryVO queryVO) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<ChineseCustomPrescription> chineseCustomPrescriptionPage = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(queryVO.getPage(), queryVO.getNum());
        IPage<ChineseCustomPrescription> list = chineseCustomPrescriptionMapper.queryChineseCustomPrescription(queryVO.getDoctorId(), queryVO.getKeyword(),chineseCustomPrescriptionPage);
        List<ChineseCustomPrescriptionVO> voList = new ArrayList<>();
        Map<Long, List<ChineseCustomPrescription>> map = list.getRecords().stream()
                .collect(Collectors.groupingBy(ChineseCustomPrescription::getGroupId, Collectors.toList()));
        if(CollectionUtils.isNotEmpty(list.getRecords())){
            Set<Long> groupIds =  list.getRecords().stream().map(ChineseCustomPrescription::getGroupId).collect(Collectors.toSet());
            List<ChineseCustomGroup> chineseCustomGroupList = chineseCustomGroupDao.listByGroupIds(groupIds);
            chineseCustomGroupList.forEach(s -> {
                ChineseCustomPrescriptionVO vo = new ChineseCustomPrescriptionVO();
                vo.setGroupName(s.getGroupName());
                List<ChineseCustomPrescriptionSubVO> subVOList = new ArrayList<>();
                List<ChineseCustomPrescription> chineseCustomPrescriptions = map.get(s.getId());
                for (ChineseCustomPrescription prescription : chineseCustomPrescriptions) {
                    ChineseCustomPrescriptionSubVO subVO = new ChineseCustomPrescriptionSubVO();
                    subVO.setId(prescription.getId());
                    subVO.setName(prescription.getName());
                    subVO.setDiagnoses(prescription.getDiagnosisKeyword());
                    //B2C获取药材详情已接入商城，此处无需再次调用商城查询
                    List<MedicineDetail> medicineDetails = getMedicineDetails(prescription);
                    subVO.setMedicineDetails(medicineDetails);
                    subVO.setDiagnosesList(getDiagnosisListByDiagnosisJsonString(prescription.getDiagnosis()));
                    subVO.setCreatedAt(prescription.getCreatedAt());
                    subVOList.add(subVO);
                }
                vo.setPrescriptions(subVOList);
                voList.add(vo);
            });
        }
        List<ChineseCustomPrescriptionSubVO> all = new ArrayList<>();
        for (ChineseCustomPrescriptionVO chineseCustomPrescriptionVO : voList) {
            all.addAll(chineseCustomPrescriptionVO.getPrescriptions());
        }
        return new PageResult<>(all,(int) list.getTotal(),queryVO.getNum(),queryVO.getPage());
    }

    @Override
    public List<ChineseCustomPrescriptionSubVO> listV3(com.drstrong.health.common.vo.prescription.ChineseCustomPrescriptionQueryVO queryVO) {
        List<ChineseCustomPrescription> list = chineseCustomPrescriptionMapper.queryChineseCustomPrescription(queryVO.getDoctorId(), queryVO.getKeyword());
        List<ChineseCustomPrescriptionVO> voList = new ArrayList<>();
        Map<Long, List<ChineseCustomPrescription>> map = list.stream()
                .collect(Collectors.groupingBy(ChineseCustomPrescription::getGroupId, Collectors.toList()));
        if(CollectionUtils.isNotEmpty(list)){
            Set<Long> groupIds =  list.stream().map(ChineseCustomPrescription::getGroupId).collect(Collectors.toSet());
            List<ChineseCustomGroup> chineseCustomGroupList = chineseCustomGroupDao.listByGroupIds(groupIds);
            chineseCustomGroupList.forEach(s -> {
                ChineseCustomPrescriptionVO vo = new ChineseCustomPrescriptionVO();
                vo.setGroupName(s.getGroupName());
                List<ChineseCustomPrescriptionSubVO> subVOList = new ArrayList<>();
                List<ChineseCustomPrescription> chineseCustomPrescriptions = map.get(s.getId());
                for (ChineseCustomPrescription prescription : chineseCustomPrescriptions) {
                    ChineseCustomPrescriptionSubVO subVO = new ChineseCustomPrescriptionSubVO();
                    subVO.setId(prescription.getId());
                    subVO.setName(prescription.getName());
                    subVO.setDiagnoses(prescription.getDiagnosisKeyword());
                    //B2C获取药材详情已接入商城，此处无需再次调用商城查询
                    List<MedicineDetail> medicineDetails = getMedicineDetails(prescription);
                    subVO.setMedicineDetails(medicineDetails);
                    subVO.setDiagnosesList(getDiagnosisListByDiagnosisJsonString(prescription.getDiagnosis()));
                    subVO.setCreatedAt(prescription.getCreatedAt());
                    subVOList.add(subVO);
                }
                vo.setPrescriptions(subVOList);
                voList.add(vo);
            });
        }
        List<ChineseCustomPrescriptionSubVO> all = new ArrayList<>();
        for (ChineseCustomPrescriptionVO chineseCustomPrescriptionVO : voList) {
            all.addAll(chineseCustomPrescriptionVO.getPrescriptions());
        }
        return all;
    }

    private List<DiagnosesVO> getDiagnosisListByDiagnosisJsonString(String jsonStr){
        if (StringUtils.isEmpty(jsonStr)) {
            return new ArrayList<>();
        }
        try {
            JSONArray jsonArray = JSONUtil.parseArray(jsonStr);
            return JSONUtil.toList(jsonArray, DiagnosesVO.class);
        } catch (Exception e) {
            log.error("中药常用方诊断信息转换异常,jsonStr={}", jsonStr, e);
        }
        return new ArrayList<>();
    }
    @Override
    public PageVO<CMSChineseCustomPrescriptionVO> pageList(CommonPrescriptonQueryVO commonPrescriptonQueryVO) {
        Page<ChineseCustomPrescription> pageList = chineseCustomPrescriptionDao.pagedQuery(commonPrescriptonQueryVO);
        List<CMSChineseCustomPrescriptionVO> voList = new ArrayList<>();
        List<ChineseCustomPrescription> list = pageList.getResult();
        if (CollectionUtils.isNotEmpty(list)) {
            Set<Long> doctorIds = list.stream().map(t -> t.getDoctorId()).collect(Collectors.toSet());
            Map<Long, String> doctorNamesMap = doctorFeignClient.doctorNames(doctorIds);
            for (ChineseCustomPrescription prescription : list) {
                //B2C获取药材详情已接入商城，此处无需再次调用商城查询
                List<MedicineDetail> medicineDetails = getMedicineDetails(prescription);
                CMSChineseCustomPrescriptionVO vo = CMSChineseCustomPrescriptionVO.builder()
                        .id(prescription.getId())
                        .name(prescription.getName())
                        .medicineDetails(medicineDetails)
                        .diagnoses(prescription.getDiagnosisKeyword())
                        .usage(JSONObject.parseObject(prescription.getUsageDosage(), Usage.class))
                        .taboo(prescription.getTaboo())
                        .advice(prescription.getAdvice())
                        .frequency(prescription.getFrequency())
                        .doctorId(prescription.getDoctorId())
                        .dosageType(prescription.getDosageType())
                        .doctorName(doctorNamesMap.get(prescription.getDoctorId()))
                        .prescriptonId(prescription.getPrescriptionId())
                        .build();
                voList.add(vo);
            }
        }
        return PageVO.newBuilder()
                .pageNo(pageList.getPageNo())
                .pageSize(pageList.getPageSize())
                .totalCount((int) pageList.getTotalCount())
                .result(voList).build();
    }

    private List<MedicineDetail> getMedicineDetails(ChineseCustomPrescription prescription) {
        //药材明细
        List<MedicineDetail> medicineDetails = JSONObject.parseArray(prescription.getMedicineDetail(), MedicineDetail.class);
        List<Long> medicineIds = medicineDetails.stream().map(m -> m.getId()).collect(Collectors.toList());
//        List<MedicineDetailBO> medicineDetailBOList = b2cFeignClient.getByIds(medicineIds);
        List<MedicineDetailBO> medicineDetailBOList = b2cFeignClient.getByIdsMall(medicineIds, prescription.getDoctorId(), null);
        if (CollectionUtils.isEmpty(medicineDetailBOList)){
            //未查询到时直接返回
            return medicineDetails;
        }
        Map<Long, MedicineDetailBO> medicineDetailBOMap = medicineDetailBOList.stream().collect(Collectors.toMap(MedicineDetailBO::getId, t -> t));
        for (MedicineDetail medicineDetail : medicineDetails) {
            MedicineDetailBO medicineDetailBO = medicineDetailBOMap.get(medicineDetail.getId());
            if(Objects.isNull(medicineDetailBO)){
                continue;
            }
            medicineDetail.setName(medicineDetailBO.getName());
            medicineDetail.setGramPrice(medicineDetailBO.getGramPrice());
            BigDecimal multiply = medicineDetail.getDecoctionGram().multiply(medicineDetailBO.getGramPrice()).setScale(2, BigDecimal.ROUND_HALF_UP);
            medicineDetail.setPrice(multiply);
        }
        return medicineDetails;
    }

    @Override
    public ResponseVO<ChineseCustomPrescriptionDetailVO> detail(Long id) {
        ChineseCustomPrescription prescription = chineseCustomPrescriptionDao.get(id);
        if (prescription == null || prescription.getInvalid() == 1) {
            return PublicService.returnResponseVO(ExceptionCodes.PARAM_ERROR, "参数错误", null);
        }
        ChineseCustomPrescriptionDetailVO vo = new ChineseCustomPrescriptionDetailVO();
        BeanUtils.copyProperties(prescription, vo);
        //药材明细
        List<MedicineDetail> medicineDetails = getMedicineDetails(prescription);
        vo.setMedicineDetails(medicineDetails);
        List<Diagnosis> diagnoses = JSONObject.parseArray(prescription.getDiagnosis(), Diagnosis.class);
        generateGb21Diagnoses(diagnoses);
        vo.setDiagnoses(diagnoses);
        //药材小计价格
        Summation summation = JSONObject.parseObject(prescription.getSummation(), Summation.class);
        BigDecimal prices = BigDecimal.ZERO;
        for (MedicineDetail medicineDetail : medicineDetails) {
            prices = prices.add(medicineDetail.getPrice());
        }
        summation.setPrices(prices);
        vo.setSummation(summation);
        vo.setUsage(JSONObject.parseObject(prescription.getUsageDosage(), Usage.class));

        return PublicService.returnResponseVO(vo);
    }

    @Override
    public ImportChinesePrescriptionInfoVO getCustomPrescriptionInfo(Long id) {
        ImportChinesePrescriptionInfoVO vo = new ImportChinesePrescriptionInfoVO();
        ChineseCustomPrescription prescription = chineseCustomPrescriptionDao.get(id);
        if (prescription == null || ObjectUtil.equals(prescription.getInvalid(), DelConstant.DEL)) {
            return vo;
        }
        List<Diagnosis> diagnoses =  JSONObject.parseArray(prescription.getDiagnosis(), Diagnosis.class);
        List<DiagnosisVO> diagnosisVOS = diagnoses.stream().map(
                diagnosis -> DiagnosisVO.builder().id(diagnosis.getId()).name(diagnosis.getName()).build()).collect(Collectors.toList());
        List<com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail> medicineDetails = JSONObject.parseArray(prescription.getMedicineDetail(), com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail.class);
        //中药房 转换商城药材信息
        getCustomMallChineseMedication(medicineDetails, prescription.getDoctorId());
        Summation summation = JSONObject.parseObject(prescription.getSummation(), Summation.class);
        summation = getSummation(medicineDetails, summation);
        List<MedicineDetailVO> medicineDetailVOS = BeanUtil.copyToList(medicineDetails, MedicineDetailVO.class);
        Usage usage = JSONObject.parseObject(prescription.getUsageDosage(), Usage.class);
        String taboo = prescription.getTaboo();
        List<String> tabooList = new ArrayList<>();
        if(StrUtil.isNotEmpty(taboo)){
            String[] tabooStrings = taboo.split(",");
            tabooList.addAll(Arrays.asList(tabooStrings));
        }
        vo = ImportChinesePrescriptionInfoVO.builder()
                .commonPrescriptionId(id)
                .prescriptionName(prescription.getName())
                .dosageType(prescription.getDosageType())
                .summation(BeanUtil.copyProperties(summation, SummationVO.class))
                .medicineDetails(medicineDetailVOS)
                .usageDosage(BeanUtil.copyProperties(usage, ChineseUsageDosageVO.class))
                .prescriptionAmount(BigDecimalUtil.F2Y(prescription.getPrescriptionAmount()))
                .taboo(tabooList)
                .advice(prescription.getAdvice())
                .prescriptionType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())
                .prescriptionBusinessType(PrescriptionBusinessTypeEnum.COMMON_PRESCRIPTION.getValue())
                .efficientStatus(prescription.getInvalid())
                .frequency(prescription.getFrequency())
                .diagnoses(diagnosisVOS)
                .originRecom(id)
                .dosageTypeStr(DosageTypeEnum.getNameByType(prescription.getDosageType()))
                .build();
        return vo;
    }

    /**
     * 重新计算小计
     * @param medicineDetailList
     * @param summation
     * @return
     */
    public Summation getSummation(List<com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail> medicineDetailList, Summation summation){
        BigDecimal prices = BigDecimal.ZERO;
        for (com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail medicineDetail : medicineDetailList) {
            prices = prices.add(medicineDetail.getPrice());
        }
        summation.setPrices(prices);
        return summation;
    }

    /**
     * 常用方转换商城药材
     * @param medicineDetailList
     * @param doctorId
     */
    public void getCustomMallChineseMedication(List<com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail> medicineDetailList, Long doctorId){
        //对接商城获取药材信息
        RecordHospitalBO recordHospitalByDoctor = doctorFeignClient.getRecordHospitalByDoctor(doctorId);
        List<Long> skuIds = medicineDetailList.stream().map(com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail::getId).collect(Collectors.toList());
        List<ChineseMedicationDTO> medicationDTOList = mallServicePlus.getChineseMedicationByIds(skuIds, recordHospitalByDoctor.getId().intValue());
        Map<Long, ChineseMedicationDTO> medicationDTOMap = medicationDTOList.stream().collect(Collectors.toMap(ChineseMedicationDTO::getId, t -> t));
        medicineDetailList.forEach(medicationRecomDetail -> {
            ChineseMedicationDTO medicationDTO = medicationDTOMap.get(medicationRecomDetail.getId());
            if (Objects.isNull(medicationDTO)) {
                log.warn("未从商城中查询到最新的中药材信息，可能已经被删除，药材id为：{}", medicationRecomDetail.getId());
                return;
            }
            medicationRecomDetail.setName(medicationDTO.getName());
            //价格转换
            medicationRecomDetail.setGramPrice(medicationDTO.getGramPrice());
            medicationRecomDetail.setPrice(medicationRecomDetail.getDecoctionGram().multiply(medicationRecomDetail.getGramPrice()).setScale(2, BigDecimal.ROUND_HALF_UP));
        });
    }

    private void generateGb21Diagnoses(List<Diagnosis> diagnoses) {
        //诊断增加gb21DiagnosisName字段
        if(CollectionUtils.isNotEmpty(diagnoses)){
            Set<Long> diagnosesIds = diagnoses.stream().map(Diagnosis::getId).collect(Collectors.toSet());
            List<ChineseDiagnosis> chineseDiagnoses = chineseDiagnosisDao.findByIds(diagnosesIds);
            Map<Long,ChineseDiagnosis> chineseDiagnosisMap = chineseDiagnoses.stream().collect(Collectors.toMap(ChineseDiagnosis::getId, c -> c));
            diagnoses.forEach(s -> {
                s.setGb21DiagnosisName(chineseDiagnosisMap.get(s.getId()).getGb21Name());
            });
        }
    }
}
