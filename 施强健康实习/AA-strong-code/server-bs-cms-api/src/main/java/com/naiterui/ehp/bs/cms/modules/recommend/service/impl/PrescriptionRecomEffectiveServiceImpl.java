package com.naiterui.ehp.bs.cms.modules.recommend.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.drstrong.health.common.response.prescription.PrescriptionBusinessRelationResponse;
import com.drstrong.health.order.remote.api.order.plus.OrderConfigRemotePlus;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.constants.ChineseConstant;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.healthmall.product.remote.plus.ProductRemotePlus;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionRecom;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionRecomDetail;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.PrescriptionRecomDetailMapper;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.PrescriptionRecomMapper;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomEffectiveService;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.ChineseMedicine;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@DS(DsName.EHP)
@Slf4j
public class PrescriptionRecomEffectiveServiceImpl implements IPrescriptionRecomEffectiveService {

    @Autowired
    private PrescriptionRecomMapper prescriptionRecomMapper;
    @Autowired
    private PrescriptionRecomDetailMapper prescriptionRecomDetailMapper;

    @Autowired
    private IPrescriptionRecomService prescriptionRecomService;

    @Resource
    OrderConfigRemotePlus orderConfigRemotePlus;

    @Resource
    ProductRemotePlus productRemotePlus;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void effectivePrescriptionRecom(PrescriptionRecom prescriptionRecom, List<PrescriptionRecomDetail> detailList) {
        if (prescriptionRecom == null) {
            return;
        }
        if (ChineseConstant.CHINESE.equals(prescriptionRecom.getRecomType())) {
            if (CollectionUtils.isEmpty(detailList)) {
                return;
            }
            List<Long> medicineIds = detailList.stream().map(PrescriptionRecomDetail::getMedicineId).collect(Collectors.toList());
            List<ChineseMedicine> chineseMedicines = prescriptionRecomMapper.selectChineseMedicineByIds(medicineIds);
            Map<Long, ChineseMedicine> chineseMedicineMap = chineseMedicines.stream().collect(Collectors.toMap(ChineseMedicine::getId, t -> t));
            updateEffectiveChinese(prescriptionRecom, detailList, chineseMedicineMap);
        } else {
            Map<Long, MedicineVO> medicineMap;
            // 西药推荐方有效状态，供应链四期上线后，走最新的逻辑
            if (orderConfigRemotePlus.checkUseNewBusiness()) {
                List<QueryAgencySkuRequest> queryAgencySkuRequestList = detailList.stream().map(prescriptionRecomDetail -> QueryAgencySkuRequest.builder()
                        .agencyId(Long.valueOf(prescriptionRecom.getAgencyId()))
                        .recommendType(prescriptionRecom.getRecomType())
                        .skuId(prescriptionRecomDetail.getMedicineId())
                        .build()).collect(Collectors.toList());
                medicineMap = productRemotePlus.queryProductDetailsByAgencySku(queryAgencySkuRequestList).stream().map(productDetailInfoDTO -> {
                    MedicineVO medicineVO = new MedicineVO();
                    medicineVO.setMedicineId(productDetailInfoDTO.getSkuId());
                    medicineVO.setMedicineCode(productDetailInfoDTO.getSkuCode());
                    return medicineVO;
                }).collect(Collectors.toMap(MedicineVO::getMedicineId, dto -> dto, (v1, v2) -> v1));
            } else {
                // 以下为老逻辑
                List<Long> medicineIds = detailList.stream().map(PrescriptionRecomDetail::getMedicineId).collect(Collectors.toList());
                Integer agencyId = prescriptionRecom.getAgencyId();
                List<Integer> agencyIdList = generateAgencyIdList(agencyId);
                List<MedicineVO> medicines = prescriptionRecomMapper.findWesternMedicineByIds(agencyIdList, medicineIds, agencyIdList.size());
                medicineMap = medicines.stream().collect(Collectors.toMap(MedicineVO::getMedicineId, t -> t));
            }
            Boolean prescriptionBusinessRelationUsed = getPrescriptionBusinessRelationUsed(prescriptionRecom);
            log.info("修改推荐处方有效状态,prescriptionRecom:{},detailList:{},medicineMap:{},prescriptionBusinessRelationUsed:{}",
                    JSONUtil.toJsonStr(prescriptionRecom), JSONUtil.toJsonStr(detailList), medicineMap, prescriptionBusinessRelationUsed);
//            updateEffectiveWestern(prescriptionRecom, detailList, medicineMap,getPrescriptionBusinessRelationUsed(prescriptionRecom));
        }
    }

    private Boolean getPrescriptionBusinessRelationUsed(PrescriptionRecom prescriptionRecom) {
        Boolean isAble = true;
        List<PrescriptionBusinessRelationResponse>  prescriptionBusinessRelationResponses =  prescriptionRecomService.getPrescriptionBusinessRelationResponse(prescriptionRecom.getPrescriptionSn());
        for (PrescriptionBusinessRelationResponse prescriptionBusinessRelationResponse : Optional.ofNullable(prescriptionBusinessRelationResponses).orElse(Collections.emptyList())) {
            if (Objects.isNull(prescriptionBusinessRelationResponse)
                    || Objects.isNull(prescriptionBusinessRelationResponse.getPrescriptionVO())
                    || Objects.isNull(prescriptionBusinessRelationResponse.getPrescriptionVO().getChinesePrescriptionInfo())
                    || Objects.equals(prescriptionBusinessRelationResponse.getPrescriptionVO().getUseState(),0)
            ){
                isAble = false;
                break;
            }
        }
        return isAble;
    }

    private List<Integer> generateAgencyIdList(Integer agencyId) {
        List<Integer> agencyIdList = new ArrayList<>();
        if (AgencyContant.ALL_AGENCY.equals(agencyId)) {
            agencyIdList.add(AgencyContant.HAINAN_AGENCY);
            agencyIdList.add(AgencyContant.TONGLU_AGENCY);
        } else if (AgencyContant.HAINAN_AGENCY.equals(agencyId)) {
            agencyIdList.add(AgencyContant.HAINAN_AGENCY);
        } else if (AgencyContant.TONGLU_AGENCY.equals(agencyId)) {
            agencyIdList.add(AgencyContant.TONGLU_AGENCY);
        } else {
            agencyIdList.add(agencyId);
        }
        return agencyIdList;
    }

    @Override
    public void effectiveSchedule() {
        List<PrescriptionRecom> prescriptionRecoms = prescriptionRecomMapper.selectAll();
        if (CollectionUtils.isEmpty(prescriptionRecoms)) {
            return;
        }
        List<PrescriptionRecomDetail> detailList = prescriptionRecomDetailMapper.selectAll();
        if (CollectionUtils.isEmpty(detailList)) {
            return;
        }
        //中药map
        List<ChineseMedicine> chineseMedicines = prescriptionRecomMapper.selectChineseMedicineByIds(null);
        Map<Long, ChineseMedicine> chineseMedicineMap = chineseMedicines.stream().collect(Collectors.toMap(ChineseMedicine::getId, t -> t));
        //西药map
        List<Integer> agencyIdList = generateAgencyIdList(AgencyContant.HAINAN_AGENCY);
        List<MedicineVO> medicines1 = prescriptionRecomMapper.findWesternMedicineByIds(agencyIdList, null, agencyIdList.size());
        Map<Long, MedicineVO> medicine1Map = medicines1.stream().collect(Collectors.toMap(MedicineVO::getMedicineId, t -> t));
        agencyIdList = generateAgencyIdList(AgencyContant.TONGLU_AGENCY);
        List<MedicineVO> medicines2 = prescriptionRecomMapper.findWesternMedicineByIds(agencyIdList, null, agencyIdList.size());
        Map<Long, MedicineVO> medicine2Map = medicines2.stream().collect(Collectors.toMap(MedicineVO::getMedicineId, t -> t));
        agencyIdList = generateAgencyIdList(AgencyContant.ALL_AGENCY);
        List<MedicineVO> medicines0 = prescriptionRecomMapper.findWesternMedicineByIds(agencyIdList, null, agencyIdList.size());
        Map<Long, MedicineVO> medicine0Map = medicines0.stream().collect(Collectors.toMap(MedicineVO::getMedicineId, t -> t));
        //推荐方药品详情map
        Map<Long, List<PrescriptionRecomDetail>> detailMap = detailList.stream().collect(Collectors.groupingBy(PrescriptionRecomDetail::getPrescriptionRecomId));
        for (PrescriptionRecom prescriptionRecom : prescriptionRecoms) {
            List<PrescriptionRecomDetail> details = detailMap.get(prescriptionRecom.getId());
            if (CollectionUtils.isEmpty(details)) {
                continue;
            }
            if (ChineseConstant.CHINESE.equals(prescriptionRecom.getRecomType())) {
                updateEffectiveChinese(prescriptionRecom, details, chineseMedicineMap);
            } else {
                Integer agencyId = prescriptionRecom.getAgencyId();
                if (AgencyContant.HAINAN_AGENCY.equals(agencyId)) {
                    updateEffectiveWestern(prescriptionRecom, details, medicine1Map,getPrescriptionBusinessRelationUsed(prescriptionRecom));
                } else if (AgencyContant.TONGLU_AGENCY.equals(agencyId)) {
                    updateEffectiveWestern(prescriptionRecom, details, medicine2Map,getPrescriptionBusinessRelationUsed(prescriptionRecom));
                } else if (AgencyContant.ALL_AGENCY.equals(agencyId)) {
                    updateEffectiveWestern(prescriptionRecom, details, medicine0Map,getPrescriptionBusinessRelationUsed(prescriptionRecom));
                }
            }
        }
    }

    private void updateEffectiveWestern(PrescriptionRecom prescriptionRecom, List<PrescriptionRecomDetail> detailList, Map<Long, MedicineVO> medicineMap,Boolean prescriptionBusinessRelationUsed) {
        log.info("updateEffectiveWestern,prescriptionRecom:{},detailList:{},medicineMap:{},prescriptionBusinessRelationUsed:{}",
                JSONUtil.toJsonStr(prescriptionRecom), JSONUtil.toJsonStr(detailList), medicineMap, prescriptionBusinessRelationUsed);
        List<PrescriptionRecomDetail> updateDetailList = new ArrayList<>();
        Optional.ofNullable(detailList).orElse(Collections.emptyList()).forEach(i->{
            if (Objects.isNull(medicineMap.get(i.getMedicineId()))){
                i.setEffective(0);
            }else {
                i.setEffective(1);
            }
        });
        // 有效情况: 不存在无效的药品，并且关联处方都为有效
        if (
                CollectionUtils.isEmpty(Optional.ofNullable(detailList).orElse(Collections.emptyList()).stream().filter(i -> Objects.equals(i.getEffective(), 0)).collect(Collectors.toList()))
                        &&
                        Boolean.TRUE.equals(prescriptionBusinessRelationUsed)
        ){
            prescriptionRecom.setEffective(1);
        }else {
            prescriptionRecom.setEffective(0);
        }
        log.info("推荐处方状态修改,prescriptionRecom:{}", JSONUtil.toJsonStr(prescriptionRecom));
//        prescriptionRecomMapper.updateEffective(prescriptionRecom);
        if (CollectionUtils.isEmpty(updateDetailList)) {
            return;
        }
        for (PrescriptionRecomDetail updateDetail : Optional.ofNullable(detailList).orElse(Collections.emptyList())) {
            log.info("推荐处方药品有效状态处理updateDetail:{}", JSONUtil.toJsonStr(updateDetail));
//        	prescriptionRecomDetailMapper.updateEffective(updateDetail.getId(), updateDetail.getEffective());
        }
    }

    private void updateEffectiveChinese(PrescriptionRecom prescriptionRecom, List<PrescriptionRecomDetail> detailList, Map<Long, ChineseMedicine> chineseMedicineMap) {
        List<PrescriptionRecomDetail> updateDetailList = new ArrayList<>();
        Integer effective = prescriptionRecom.getEffective();
        Boolean effectiveUpdate = false;
        Integer size = 0;
        for (PrescriptionRecomDetail detail : detailList) {
            Long medicineId = detail.getMedicineId();
            if (chineseMedicineMap.get(medicineId) == null && detail.getEffective() == 1) {
                detail.setEffective(0);
                updateDetailList.add(detail);
            }
            if (chineseMedicineMap.get(medicineId) != null && detail.getEffective() == 0) {
                detail.setEffective(1);
                updateDetailList.add(detail);
            }
            if (effective == 1 && chineseMedicineMap.get(medicineId) == null) {
                effectiveUpdate = true;
            }
            if (effective == 0 && chineseMedicineMap.get(medicineId) != null) {
                size += 1;
            }
        }
        if (effective == 0 && size.equals(detailList.size())) {
            prescriptionRecom.setEffective(1);
            effectiveUpdate = true;
        }
        if (effective == 1 && effectiveUpdate) {
            prescriptionRecom.setEffective(0);
        }
        if (effectiveUpdate) {
            prescriptionRecomMapper.updateEffective(prescriptionRecom);
        }
        if (CollectionUtils.isEmpty(updateDetailList)) {
            return;
        }
        for (PrescriptionRecomDetail updateDetail : updateDetailList) {
        	prescriptionRecomDetailMapper.updateEffective(updateDetail.getId(), updateDetail.getEffective());
        }
    }
}
