package com.naiterui.ehp.bs.recommend.service.combination.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.combination.VirtualCombinationPrescriptionDTO;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.PrescriptionBusinessTypeEnum;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionVirtualEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.dto.RepairVirtualCombinationDTO;
import com.naiterui.ehp.bs.recommend.dto.prescription.CombinationPrescriptionItemDTO;
import com.naiterui.ehp.bs.recommend.mapper.combination.CombinationPrescriptionVirtualMapper;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomDiagnosisService;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionV2Service;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionVirtualService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author Zan
 * @Create 2025/7/31 16:45
 * @ClassName: CombinationPrescriptionVirtualServiceImpl
 * @Description : 虚拟推荐方ServiceImpl
 */
@Service
@Slf4j
public class CombinationPrescriptionVirtualServiceImpl extends ServiceImpl<CombinationPrescriptionVirtualMapper, CombinationPrescriptionVirtualEntity> implements ICombinationPrescriptionVirtualService {

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private ICombinationPrescriptionV2Service combinationPrescriptionV2Service;

    @Resource
    private IDrMedicationRecomDiagnosisService drMedicationRecomDiagnosisService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveVirtualCombinationPrescription(VirtualCombinationPrescriptionDTO dto) {
        log.info("保存虚拟推荐方入参 dto:{}", JSONObject.toJSONString(dto));
        if (ObjectUtil.isNull(dto) || ObjectUtil.isNull(dto.getVirtualCombinationSn()) || ObjectUtil.isNull(dto.getCombinationSn())
                || ObjectUtil.isNull(dto.getParentInstanceSn())) {
            log.error("保存虚拟推荐方失败，入参dto:{}", JSONObject.toJSONString(dto));
            return;
        }
        CombinationPrescriptionVirtualEntity entity = new CombinationPrescriptionVirtualEntity();
        entity.setVirtualCombinationSn(dto.getVirtualCombinationSn());
        entity.setCombinationSn(dto.getCombinationSn());
        entity.setParentInstanceSn(dto.getParentInstanceSn());
        entity.setDetailInfo(dto.getDetailInfo());
        entity.setDiagnosisInfo(dto.getDiagnosisInfo());
        this.save(entity);
    }

    @Override
    public CombinationPrescriptionVirtualEntity queryVirtualCombinationBySn(String virtualCombinationSn) {
        if (StrUtil.isEmpty(virtualCombinationSn)) {
            return null;
        }
        return getOne(Wrappers.<CombinationPrescriptionVirtualEntity>lambdaQuery()
                .eq(CombinationPrescriptionVirtualEntity::getVirtualCombinationSn, virtualCombinationSn)
                .eq(CombinationPrescriptionVirtualEntity::getDelFlag, DelFlagEnum.NO.getValue()));
    }

    @Override
    public Map<String, CombinationPrescriptionVirtualEntity> queryVirtualCombinationMapBySnList(List<String> virtualCombinationSnList) {
        if (CollectionUtil.isEmpty(virtualCombinationSnList)) {
            return null;
        }
        List<CombinationPrescriptionVirtualEntity> list = list(Wrappers.<CombinationPrescriptionVirtualEntity>lambdaQuery()
                .in(CombinationPrescriptionVirtualEntity::getVirtualCombinationSn, virtualCombinationSnList)
                .eq(CombinationPrescriptionVirtualEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        return list.stream().collect(Collectors.toMap(CombinationPrescriptionVirtualEntity::getVirtualCombinationSn, Function.identity()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void repairVirtualCombination(RepairVirtualCombinationDTO repairVirtualCombinationDTO) {
        String virtualCombinationSn = repairVirtualCombinationDTO.getVirtualCombinationSn();
        String lastParentInstanceSn = repairVirtualCombinationDTO.getParentInstanceSn();
        if (ObjectUtil.isNull(repairVirtualCombinationDTO) || ObjectUtil.isNull(virtualCombinationSn)
                || ObjectUtil.isNull(lastParentInstanceSn)) {
            log.error("保存虚拟推荐方入参为空，virtualCombinationMqMsg:{}", JSONObject.toJSONString(repairVirtualCombinationDTO));
            return;
        }
        VirtualCombinationPrescriptionDTO dto = new VirtualCombinationPrescriptionDTO();
        dto.setVirtualCombinationSn(virtualCombinationSn);
        dto.setParentInstanceSn(lastParentInstanceSn);

        // 获取虚拟推荐方的关联关系
        String associationCombinationSn = repairVirtualCombinationDTO.getCombinationSn();
        dto.setCombinationSn(associationCombinationSn);

        // 处理药品（整合成skuType、skuCode、skuName、skuNum）
        List<PrescriptionInstanceRelation> relations = prescriptionInstanceRelationService.queryByParentInstanceSn(lastParentInstanceSn);
        List<CombinationPrescriptionItemDTO> prescriptionItemDTOList = combinationPrescriptionV2Service.buildCombinationPrescriptionItems(relations);
        if (CollectionUtil.isEmpty(prescriptionItemDTOList)) {
            log.error("药品为空，保存虚拟推荐方失败，repairVirtualCombinationDTO:{}", JSONObject.toJSONString(repairVirtualCombinationDTO));
            return;
        }
        prescriptionItemDTOList.forEach(prescriptionItemDTO -> {
            if (ObjectUtil.equals(ProductTypeEnum.CHINESE_PATENT.getCode(), prescriptionItemDTO.getMedicineType())) {
                prescriptionItemDTO.setMedicineType(ProductTypeEnum.MEDICINE.getCode());
            }
        });
        dto.setDetailInfo(JSONObject.toJSONString(prescriptionItemDTOList));

        // 处理诊断
        List<Long> instanceIdList = relations.stream().filter(r -> ObjectUtil.equals(com.drstrong.health.common.enums.PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue(), r.getInstanceType())
                        || (ObjectUtil.equals(com.drstrong.health.common.enums.PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue(), r.getInstanceType())
                        && ObjectUtil.equals(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue(), r.getInstanceBusinessType())))
                .map(PrescriptionInstanceRelation::getInstanceId)
                .distinct()
                .collect(Collectors.toList());
        List<DiagnosisVO> diagnosisVOList = drMedicationRecomDiagnosisService.queryDiagnosisVOByInstanceIdList(instanceIdList);
        if (CollectionUtil.isEmpty(diagnosisVOList)) {
            log.error("诊断为空，保存虚拟推荐方失败，repairVirtualCombinationDTO:{}", JSONObject.toJSONString(repairVirtualCombinationDTO));
            return;
        }
        dto.setDiagnosisInfo(JSONObject.toJSONString(diagnosisVOList));
        this.saveVirtualCombinationPrescription(dto);
    }
}
