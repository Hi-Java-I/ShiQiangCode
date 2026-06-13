package com.naiterui.ehp.bs.cms.modules.recommend.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.product.model.response.medicine.MedicineUsageDetailVO;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import com.naiterui.ehp.bp.constants.ChineseConstant;
import com.naiterui.ehp.bs.cms.common.constants.RecomTypeEnum;
import com.naiterui.ehp.bs.cms.common.enums.AgencyEnum;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.*;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.PrescriptionRecomDetailHistoryMapper;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.PrescriptionRecomDiagnosisHistoryMapper;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.PrescriptionRecomHistoryMapper;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomEffectiveService;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomHistoryService;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.*;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.ChineseMedicineDetail;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.Diagnosis;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.Medicine;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.WesternMedicineDetail;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DoctorVO;
import com.naiterui.ehp.bs.cms.modules.user.service.IDoctorService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 处方推荐修改历史记录表
 *
 * @author zzw
 * @date 2021-11-02 15:35:19
 */
@Service
public class PrescriptionRecomHistoryServiceImpl extends ServiceImpl<PrescriptionRecomHistoryMapper, PrescriptionRecomHistory> implements IPrescriptionRecomHistoryService {

    @Autowired
    PrescriptionRecomHistoryMapper prescriptionRecomHistoryMapper;

    @Autowired
    PrescriptionRecomDiagnosisHistoryMapper prescriptionRecomDiagnosisHistoryMapper;

    @Autowired
    PrescriptionRecomDetailHistoryMapper prescriptionRecomDetailHistoryMapper;

    @Autowired
    private IPrescriptionRecomEffectiveService prescriptionRecomEffectiveService;

    @Resource
    private IPrescriptionRecomService prescriptionRecomService;

    @Autowired
    private IDoctorService doctorService;

    @Autowired
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    private final String[] SOURCE = new String[]{"","平台","医生"};
    private final String[] AGENCY_NAME = new String[]{ "桐庐与海南医院","海南医院","桐庐医院" };

    @Value("${strong.storage.config.domain}")
    private String qiniuDomain;

    @Override
    public PageVO<PrescriptionRecomHistoryVO> getListPage(PageParamsVO pageParamsVO, PrescriptionRecomQueryVO prescriptionRecomQueryVO) {
        QueryWrapper<PrescriptionRecomHistory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("prescription_recom_id", prescriptionRecomQueryVO.getId());
        queryWrapper.orderByDesc("history_version");
        IPage<PrescriptionRecomHistory> pageResult = this.baseMapper.selectPage(pageParamsVO.getPage(), queryWrapper);
        List<PrescriptionRecomHistoryVO> voList = new ArrayList<>();
        List<PrescriptionRecomHistory> records = pageResult.getRecords();
        records.forEach(r -> {
            PrescriptionRecomHistoryVO vo = new PrescriptionRecomHistoryVO();
            BeanUtils.copyProperties(r, vo);
            voList.add(vo);
        });
        return PageVO.toPageVo(voList, pageResult.getTotal(), (int) pageResult.getPages(), (int) pageResult.getCurrent());
    }

    @Override
    public PrescriptionRecomChineseDetailVO chineseDetail(Long recomId, Long id) throws BusinessException {
        PrescriptionRecom prescriptionRecom = new PrescriptionRecom();
        PrescriptionRecomHistory prescriptionRecomHistory = prescriptionRecomHistoryMapper.selectById(id);
        if (prescriptionRecomHistory == null || !ChineseConstant.CHINESE.equals(prescriptionRecomHistory.getRecomType())) {
            throw new BusinessException("参数错误");
        }
        BeanUtils.copyProperties(prescriptionRecomHistory,prescriptionRecom);
        PrescriptionRecomChineseDetailVO vo = new PrescriptionRecomChineseDetailVO();
        BeanUtils.copyProperties(prescriptionRecom, vo);
        List<Diagnosis> diagnoses = getDiagnoses(recomId, id);
        vo.setId(recomId);
        vo.setDiagnoses(diagnoses);
        vo.setSourceStr(SOURCE[prescriptionRecom.getPrescriptionSource()]);
        // 中药房1.1 暂时对中西药 互联网医院 展示做区分
        if (!Objects.equals(prescriptionRecom.getRecomType(), RecomTypeEnum.RECOM_TYPE_CH.getCode()) || Objects.equals(prescriptionRecom.getAgencyId(), com.naiterui.ehp.bp.constants.AgencyEnum.ALL.getCode()) ){
            vo.setAgencyName(AGENCY_NAME[prescriptionRecom.getAgencyId()]);
        }else {
            vo.setNewAgencyName(AgencyEnum.val(prescriptionRecom.getAgencyId()).getContent());
        }
        //获取医生集合
        List<Long> doctorIds = new ArrayList<>();
        doctorIds.add(prescriptionRecom.getDoctorId());
        Map<Integer,String> map = doctorService.findList(null,doctorIds).stream().collect(Collectors.toMap(DoctorVO::getId, DoctorVO::getName));
        vo.setDoctor(map.get(Integer.parseInt(String.valueOf(prescriptionRecom.getDoctorId()))) + "(" + prescriptionRecom.getDoctorId().toString() + ")");
        List<PrescriptionRecomDetail> detailList = new ArrayList<>();
        List<PrescriptionRecomDetailHistory> prescriptionRecomDetailHistories = prescriptionRecomDetailHistoryMapper.selectByRecomIdAndHistoryId(recomId, id);
        prescriptionRecomDetailHistories.forEach(p -> {
            PrescriptionRecomDetail prescriptionRecomDetail = new PrescriptionRecomDetail();
            BeanUtils.copyProperties(p,prescriptionRecomDetail);
            detailList.add(prescriptionRecomDetail);
        });
        //prescriptionRecomEffectiveService.effectivePrescriptionRecom(prescriptionRecom, detailList);
        List<ChineseMedicineDetail> medicines = new ArrayList<>();
        for (PrescriptionRecomDetail detail : detailList) {
            ChineseMedicineDetail medicine = new ChineseMedicineDetail();
            BeanUtils.copyProperties(detail, medicine);
            medicines.add(medicine);
        }
        vo.setMedicines(medicines);
        vo.setUsage(JSONObject.parseObject(prescriptionRecom.getUsageDosage(), UsageBO.class));
        return vo;
    }

    @Override
    public PrescriptionRecomDetailVO detail(Long recomId, Long id) throws BusinessException {
        PrescriptionRecom prescriptionRecom = new PrescriptionRecom();
        PrescriptionRecomHistory prescriptionRecomHistory = prescriptionRecomHistoryMapper.selectById(id);
        if (prescriptionRecomHistory == null || !ChineseConstant.WESTERN.equals(prescriptionRecomHistory.getRecomType())) {
            throw new BusinessException("参数错误");
        }
        BeanUtils.copyProperties(prescriptionRecomHistory,prescriptionRecom);

        PrescriptionRecomDetailVO vo = new PrescriptionRecomDetailVO();
        BeanUtils.copyProperties(prescriptionRecom, vo);
        //拼接域名
        PrescriptionRecomServiceImpl.setPrescriptionRecomImageUrl(prescriptionRecom, vo, qiniuDomain);
        List<Diagnosis> diagnoses = getDiagnoses(recomId, id);
        vo.setId(recomId);
        vo.setDiagnoses(diagnoses);
        vo.setSource(prescriptionRecom.getPrescriptionSource());
        vo.setSourceStr(SOURCE[prescriptionRecom.getPrescriptionSource()]);
        vo.setAgencyName(AGENCY_NAME[prescriptionRecom.getAgencyId()]);
        vo.setPrescriptionBusinessRelationResponses(prescriptionRecomService.getPrescriptionBusinessRelationResponse(prescriptionRecom.getPrescriptionSn()));
        //来源明细为空时, 默认与推荐说明一致
        if (StringUtils.isEmpty(vo.getSourceRemark())) {
            vo.setSourceRemark(vo.getRecomReason());
        }
        //获取医生集合
        List<Long> doctorIds = new ArrayList<>();
        doctorIds.add(prescriptionRecom.getDoctorId());
        Map<Integer,String> map = doctorService.findList(null,doctorIds).stream().collect(Collectors.toMap(DoctorVO::getId, DoctorVO::getName));
        if (prescriptionRecom.getDoctorId() != null) {
            vo.setDoctor(map.get(Integer.parseInt(String.valueOf(prescriptionRecom.getDoctorId()))) + "(" + prescriptionRecom.getDoctorId().toString() + ")");
            vo.setDoctorId(prescriptionRecom.getDoctorId());
            vo.setDoctorName(map.get(Integer.parseInt(String.valueOf(prescriptionRecom.getDoctorId()))));
        }
        List<PrescriptionRecomDetail> detailList = new ArrayList<>();
        List<PrescriptionRecomDetailHistory> prescriptionRecomDetailHistories = prescriptionRecomDetailHistoryMapper.selectByRecomIdAndHistoryId(recomId, id);
        prescriptionRecomDetailHistories.forEach(p -> {
            PrescriptionRecomDetail prescriptionRecomDetail = new PrescriptionRecomDetail();
            BeanUtils.copyProperties(p,prescriptionRecomDetail);
            detailList.add(prescriptionRecomDetail);
        });
        List<WesternMedicineDetail> medicines = new ArrayList<>();
        List<Long> ids = detailList.stream().map(m -> m.getMedicineId()).collect(Collectors.toList());
        // List<Medicine> westernMedicines = prescriptionRecomHistoryMapper.selectAllWesternMedicineByIds(ids);
        List<MedicineUsageDetailVO> medicineUsageDetailVOS = productBussinessRemoteApi.getMedicineUsageDetail(ids, prescriptionRecom.getAgencyId()).getData();
        prescriptionRecomEffectiveService.effectivePrescriptionRecom(prescriptionRecom, detailList);
        //Map<Long, Medicine> medicineMap = westernMedicines.stream().collect(Collectors.toMap(Medicine::getMedicineId, c -> c));
        Map<Long, MedicineUsageDetailVO> medicineMap = medicineUsageDetailVOS.stream().collect(Collectors.toMap(MedicineUsageDetailVO::getMedicineId, c -> c));
        for (PrescriptionRecomDetail detail : detailList) {
            WesternMedicineDetail medicine = new WesternMedicineDetail();
            BeanUtils.copyProperties(detail, medicine);
            StringBuilder sb = new StringBuilder();
            MedicineUsageDetailVO medicineUsageDetailVO = medicineMap.get(medicine.getMedicineId());
            if (medicineUsageDetailVO != null) {
                medicine.setMedicineCode(medicineUsageDetailVO.getMedicineCode());
                medicine.setMedicineName(medicineUsageDetailVO.getMedicineName());
/*                Double dosageCycle = m.getDosageCycle();
                DecimalFormat df = new DecimalFormat("##.##");
                String dosageCycleStr = df.format(dosageCycle);
                generateUsageDosageStr(m, dosageCycleStr, sb);
                medicine.setUsageDosage(sb.toString());*/
                StringBuilder str = new StringBuilder();
                str.append(medicineUsageDetailVO.getDosageCycle())
                        .append(",每次").append(medicineUsageDetailVO.getEachDosageCount()).append(medicineUsageDetailVO.getEachDoseUnit()).append(",")
                        .append(medicineUsageDetailVO.getUsageTime()).append(medicineUsageDetailVO.getUsageMethod());
                medicine.setUsageDosage(str.toString());
                medicine.setMedicineUnit(medicineUsageDetailVO.getQuantityUnit());
            }
            medicines.add(medicine);
        }
        vo.setMedicines(medicines);
        return vo;
    }

    private List<Diagnosis> getDiagnoses(Long recomId,Long historyId) {
        List<PrescriptionRecomDiagnosisHistory> prescriptionRecomDiagnosisHistories = prescriptionRecomDiagnosisHistoryMapper.selectByRecomIdAndHistoryId(recomId, historyId);
        List<Diagnosis> diagnoses = new ArrayList<>();
        for (PrescriptionRecomDiagnosisHistory prescriptionRecomDiagnosisHistory : prescriptionRecomDiagnosisHistories) {
            Diagnosis diagnosis = new Diagnosis();
            diagnosis.setId(prescriptionRecomDiagnosisHistory.getDiagnosisId());
            diagnosis.setName(prescriptionRecomDiagnosisHistory.getDiagnosisName());
            diagnosis.setChinese(prescriptionRecomDiagnosisHistory.getRecomType());
            diagnoses.add(diagnosis);
        }
        return diagnoses;
    }

    private void generateUsageDosageStr(Medicine m, String dosageCycleStr, StringBuilder sb) {
        if (!"隔日".equals(m.getDosageCycleUnit())) {
            sb.append("每");
        }
        sb.append(("1".equals(dosageCycleStr) ? "" : dosageCycleStr) + m.getDosageCycleUnit() + m.getDosageCount() + "次，");
        sb.append("每次" + m.getEachDosageCount() + m.getEachDoseUnit() + "，");
        sb.append(m.getUsageTime() + m.getUsageMethod());
    }
}