package com.naiterui.ehp.bs.recommend.service.postsaleservice.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.dto.prescription.MedicationDealDTO;
import com.drstrong.health.common.mq.MedicationPlanMqMsg;
import com.naiterui.ehp.bp.constants.MedicationPlanConstant;
import com.naiterui.ehp.bp.domain.medicationPlan.PatientMedicationSchedule;
import com.naiterui.ehp.bp.domain.medicine.ChineseMedicine;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomOffline;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.config.HealthMallConfig;
import com.naiterui.ehp.bs.recommend.mall.MallOrderRemoteServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.ChineseMedicineMapper;
import com.naiterui.ehp.bs.recommend.mapper.MedicationRecomDetailMapper;
import com.naiterui.ehp.bs.recommend.mapper.PatientMedicationScheduleMapper;
import com.naiterui.ehp.bs.recommend.remote.IB2cFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.OrderRemoteService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomOfflineService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomService;
import com.naiterui.ehp.bs.recommend.service.IHistoryDataDealService;
import com.naiterui.ehp.bs.recommend.service.postsaleservice.MedicationService;
import com.naiterui.ehp.bs.recommend.util.DateTimeUtil;
import com.naiterui.ehp.bs.recommend.vo.postsale.MedicationDetailVO;
import com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MedicationServiceImpl implements MedicationService {
    @Autowired
    private MedicationRecomDetailMapper detailMapper;
    @Autowired
    private ChineseMedicineMapper chineseMedicineMapper;
    @Autowired
    private IB2cFeignClient b2cFeignClient;
    @Resource
    private MallOrderRemoteServicePlus mallOrderRemoteServicePlus;
    @Autowired
    private IDrMedicationRecomService drMedicationRecomService;
    @Autowired
    private IHistoryDataDealService historyDataDealService;
    @Autowired
    private IDrMedicationRecomOfflineService drMedicationRecomOfflineService;
    @Autowired
    private PatientMedicationScheduleMapper patientMedicationScheduleMapper;

    @Resource
    private HealthMallConfig healthMallConfig;

    @Resource
    private OrderRemoteService orderRemoteService;

    @Override
    public List<MedicineDetail> getMedicineDetails(Long recommendId) {
        MedicationDetailVO detailVO = detailMapper.getDetail(recommendId);
        List<MedicineDetail> medicineDetails = JSONObject.parseArray(detailVO.getMedicineDetail(), MedicineDetail.class);
        List<Long> ids = medicineDetails.stream().map(t -> t.getId()).collect(Collectors.toList());
        List<ChineseMedicine> chineseMedicineCodes = chineseMedicineMapper.getMedicineCodeByIds(ids);
        Map<Long, String> codeMap = chineseMedicineCodes.stream().collect(Collectors.toMap(t -> t.getId(), t -> t.getCode()));
        for (MedicineDetail medicineDetail : medicineDetails) {
            medicineDetail.setCode(codeMap.get(medicineDetail.getId()));
            medicineDetail.setGram(medicineDetail.getDecoctionGram().multiply(new BigDecimal(detailVO.getPostsNum())));
            medicineDetail.setRealPay(medicineDetail.getPrice().multiply(new BigDecimal(detailVO.getPostsNum())));
            medicineDetail.setDecoctionGram(medicineDetail.getGram());
        }
        return medicineDetails;
    }

    /**
     * 根据起始日期和结束日期初始化用药计划数据
     * @param startDateStr
     * @param endDateStr
     */
    @Override
    public void initMedication(String startDateStr, String endDateStr) {
        log.info("===================================开始处理{}至{}的历史数据===================================", startDateStr, endDateStr);
        LocalDate startLocalDate = DateTimeUtil.strConvertToLocalDate(startDateStr);
        LocalDate endLocalDate = DateTimeUtil.strConvertToLocalDate(endDateStr);
        Set<String> businessIdSet = new HashSet<>();
        for (LocalDate date = endLocalDate; !date.isBefore(startLocalDate); date = date.minusDays(1)) {
            log.info("开始处理{}的历史数据", date);
            Date startDate = DateTimeUtil.getLocalDateDayStartConvertToDate(date);
            Date endDate = DateTimeUtil.getLocalDateDayEndConvertToDate(date);
            String start = DateTimeUtil.dateTimeConvertToStr(startDate);
            String end = DateTimeUtil.dateTimeConvertToStr(endDate);
            List<MedicationDealDTO> list = new ArrayList<>();
            // 查询所有西药订单
            // 返回list中包含recomId，signDate，recomType
            // 需要处理doctorId，patientId，businessId
            //List<MedicationDealDTO> westernOrderList = b2cFeignClient.getInitMedicationWesternOrderListByDate(start, end);
            List<MedicationDealDTO> westernOrderList;
            if (healthMallConfig.getRecommendAddToMallCart()) {
                westernOrderList = orderRemoteService.getInitMedicationWesternOrderListByDate(start, end);
            } else {
                westernOrderList = b2cFeignClient.getInitMedicationWesternOrderListByDate(start, end);
            }
            consummateOnlineListInfo(MedicationPlanConstant.PRESCRIPTION_TYPE_WESTERN, westernOrderList);
            if (CollUtil.isEmpty(westernOrderList)) {
                log.info("{}一共有0条西药订单需要处理", date);
            } else {
                list.addAll(westernOrderList);
                log.info("{}一共有{}条西药订单需要处理", date, westernOrderList.size());
            }

            // 查询所有中药订单
            // 返回list中包含recomId，signDate，recomType
            // 需要处理doctorId，patientId，businessId
            List<MedicationDealDTO> chineseOrderList = mallOrderRemoteServicePlus.getInitMedicationChineseOrderListByDate(start, end);
            consummateOnlineListInfo(MedicationPlanConstant.PRESCRIPTION_TYPE_CHINESE, chineseOrderList);
            if (CollUtil.isEmpty(chineseOrderList)) {
                log.info("{}一共有0条中药订单需要处理", date);
            } else {
                list.addAll(chineseOrderList);
                log.info("{}一共有{}条中药订单需要处理", date, chineseOrderList.size());
            }

            // 查询所有线下处方
            List<MedicationDealDTO> offLineDiseaseList = drMedicationRecomOfflineService.getInitMedicationOffRecomListByDate(start, end);
            if (CollUtil.isEmpty(offLineDiseaseList)) {
                log.info("{}一共有0条线下处方需要处理", date);
            } else {
                list.addAll(offLineDiseaseList);
                log.info("{}一共有{}条线下处方需要处理", date, offLineDiseaseList.size());
            }

            log.info("{}一共有{}条数据需要处理", date, CollUtil.isEmpty(list) ? 0 : list.size());
            if (CollUtil.isNotEmpty(list)) {
                Map<String, List<MedicationDealDTO>> map = list.stream().collect(Collectors.groupingBy(MedicationDealDTO::getBusinessId));
                map.keySet().forEach(businessId -> {
                    List<MedicationDealDTO> dealList = map.get(businessId);
                    if (dealList.size() > 1) {
                        dealList = dealList.stream().sorted(Comparator.comparing(MedicationDealDTO::getDealDate).reversed()).collect(Collectors.toList());
                        if (businessIdSet.add(businessId)) {
                            dealMedication(dealList.get(0));
                        }
                    } else {
                        if (businessIdSet.add(businessId)) {
                            dealMedication(dealList.get(0));
                        }
                    }
                });
            }
        }
        log.info("===================================历史数据处理结束===================================");
    }

    @Override
    public Boolean checkEffectiveMedicationScheduleStatusByOfflineCaseId(String offlineCaseId) {
        LambdaQueryWrapper<PatientMedicationSchedule> queryWrapper = Wrappers.<PatientMedicationSchedule>lambdaQuery()
                .eq(PatientMedicationSchedule::getBusinessId, offlineCaseId)
                .eq(PatientMedicationSchedule::getPrescriptionType, 3)
                .eq(PatientMedicationSchedule::getEffectiveFlag, 0)
                .eq(PatientMedicationSchedule::getExpiredFlag, 0);
        return patientMedicationScheduleMapper.selectCount(queryWrapper) > 0 ? Boolean.TRUE : Boolean.FALSE;
    }

    /**
     * 根据线上处方类型和集合处理医生患者信息
     * @param recomType
     * @param list
     */
    private void consummateOnlineListInfo(Integer recomType, List<MedicationDealDTO> list) {
        if (CollUtil.isNotEmpty(list)) {
            List<Long> recomIdList = list.stream().map(MedicationDealDTO::getRecomId).collect(Collectors.toList());
            List<MedicationRecom> recomList = drMedicationRecomService.getOnlinePresInfoByTypeAndIdList(recomType, recomIdList);
            list.forEach(dto -> {
                MedicationRecom recom = recomList.stream().filter(item -> Objects.equals(dto.getRecomId(), item.getId())).findFirst().orElse(new MedicationRecom());
                dto.setDoctorId(recom.getDoctorId());
                dto.setPatientId(recom.getPatientId());
                dto.buildBusinessId();
            });
        }
    }

    private void dealMedication(MedicationDealDTO dto) {
        LambdaQueryWrapper<PatientMedicationSchedule> queryWrapper = Wrappers.<PatientMedicationSchedule>lambdaQuery()
                .eq(PatientMedicationSchedule::getPrescriptionId, dto.getRecomId())
                .eq(PatientMedicationSchedule::getPrescriptionType, dto.getRecomType());
        if (patientMedicationScheduleMapper.selectCount(queryWrapper) > 0) {
            return;
        }
        MedicationPlanMqMsg msg = new MedicationPlanMqMsg();
        msg.setRecomId(dto.getRecomId());
        msg.setRecomType(dto.getRecomType());
        msg.setSignOrUploadDate(dto.getDealDate());
        try {
            if (Objects.equals(dto.getRecomType(), MedicationPlanConstant.PRESCRIPTION_TYPE_WESTERN) || Objects.equals(dto.getRecomType(), MedicationPlanConstant.PRESCRIPTION_TYPE_CHINESE)) {
                historyDataDealService.signForGenerateMedicationPlan(msg);
            } else if (Objects.equals(dto.getRecomType(), MedicationPlanConstant.PRESCRIPTION_TYPE_OFF_LINE)){
                DrMedicationRecomOffline drMedicationRecomOffline = drMedicationRecomOfflineService.getPresById(msg.getRecomId());
                msg.setOfflineCaseId(drMedicationRecomOffline.getOfflineCaseId());
                historyDataDealService.addOfflineCaseGenerateMedicationPlan(msg);
            }
        } catch (Exception e) {
            log.error("历史数据处理失败，msg数据为：{}", msg);
        }
    }

}
