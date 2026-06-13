package com.naiterui.ehp.bs.cms.modules.doctorLabel.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.finance.model.request.SunshineIncomeLabelRequest;
import com.naiterui.ehp.bs.cms.common.enums.LabelEnum;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.constants.LabelConstant;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorInfoDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelHistoryEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelResultEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper.DlDoctorLabelHistoryMapper;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper.DlDoctorLabelResultMapper;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.DoctorLabelResultService;
import com.naiterui.ehp.bs.cms.modules.user.mapper.DoctorMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


@Service
@Slf4j
public class DoctorLabelResultServiceImpl extends ServiceImpl<DlDoctorLabelResultMapper, DlDoctorLabelResultEntity> implements DoctorLabelResultService {

    @Autowired
    private DlDoctorLabelResultMapper dlDoctorLabelResultMapper;

    @Autowired
    private DlDoctorLabelHistoryMapper dlDoctorLabelHistoryMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    @Override
    public void generateDoctorLabelResult(List<DlDoctorLabelResultEntity> nowList, Integer labelTemplate) {
        log.info("generateDoctorLabelResult 开始");
        nowList = unrepeated(nowList);
        LabelEnum.DoctorLabelEnum doctorLabelEnum = LabelEnum.DoctorLabelEnum.getTitleEnumByCode(labelTemplate);
        switch (doctorLabelEnum) {
            case TAIL:
            case WAIST:
            case HEAD:
            case FAMOUS:
                batchAllInsert(nowList);
                break;
            case INACTIVE:
            case RECALL:
            case GUNNER:
            case CONVERSION:
                batchOperate(nowList);
                break;
            default:
                break;
        }
        log.info("generateDoctorLabelResult 结束");
    }

    private List<DlDoctorLabelResultEntity> unrepeated(List<DlDoctorLabelResultEntity> nowList){
        if(CollectionUtils.isEmpty(nowList)){
            return Collections.EMPTY_LIST;
        }
        List<DlDoctorLabelResultEntity> distinctClass = nowList.stream()
                .collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(o -> o.getDoctorId() + ";" + o.getLabelId()))), ArrayList::new));
        return distinctClass;
    }

    private void batchAllInsert(List<DlDoctorLabelResultEntity> nowList){
        if(CollectionUtils.isEmpty(nowList)){
            return;
        }
        // 可能会有重复插入
        nowList = buildNowList(nowList);
        doctorLabelResultInsert(nowList);
        List<DlDoctorLabelHistoryEntity> historyList = new ArrayList<>();
        for (DlDoctorLabelResultEntity nowEntity : nowList) {
            historyList.add(buildHistoryEntity(nowEntity, LabelConstant.OPERATE_TYPE_ADD));
        }
        doctorLabelHistoryInsert(historyList);
    }

    private void batchOperate(List<DlDoctorLabelResultEntity> nowList){
        String labelId = nowList.get(0).getLabelId();
        nowList = buildNowList(nowList);
        List<DlDoctorLabelResultEntity> beforeList = dlDoctorLabelResultMapper.selectByLabelId(labelId);
        List<DlDoctorLabelHistoryEntity> historyList = compareResult(nowList, beforeList);
        List<DlDoctorLabelHistoryEntity> beforeHistoryList = dlDoctorLabelHistoryMapper.selectByLabelId(labelId);
        compareHistory(historyList,beforeHistoryList);
    }

    private List<DlDoctorLabelResultEntity> buildNowList(List<DlDoctorLabelResultEntity> nowList){
        if(CollectionUtils.isEmpty(nowList)){
           return Collections.EMPTY_LIST;
        }
        List<Long> doctorIdList = nowList.stream().map(DlDoctorLabelResultEntity::getDoctorId).collect(Collectors.toList());
        List<DoctorInfoDTO> doctorInfoList = doctorMapper.getDoctorNameByIdList(doctorIdList);
        if(CollectionUtils.isEmpty(doctorInfoList)){
            for (DlDoctorLabelResultEntity doctorLabelResultEntity : nowList) {
                doctorLabelResultEntity.setUcDoctorId(0L);
                doctorLabelResultEntity.setDoctorName("");
                doctorLabelResultEntity.setDoctorPhone("");
            }
            return nowList;
        }
        for (DlDoctorLabelResultEntity doctorLabelResultEntity : nowList) {
            for (DoctorInfoDTO doctorInfoDTO : doctorInfoList) {
                if(Objects.equals(doctorLabelResultEntity.getDoctorId(),doctorInfoDTO.getDoctorId())){
                    doctorLabelResultEntity.setUcDoctorId(doctorInfoDTO.getUcDoctorId());
                    doctorLabelResultEntity.setDoctorName(doctorInfoDTO.getDoctorName());
                    doctorLabelResultEntity.setDoctorPhone(doctorInfoDTO.getDoctorPhone());
                }
            }
        }
        return nowList;
    }

    private void compareHistory(List<DlDoctorLabelHistoryEntity> nowHistoryList,
                                List<DlDoctorLabelHistoryEntity> beforeHistoryList){
        List<DlDoctorLabelHistoryEntity> deleteHistoryList = new ArrayList<>();
        List<DlDoctorLabelHistoryEntity> addHistoryList = new ArrayList<>();
        List<DlDoctorLabelHistoryEntity> updateHistoryList = new ArrayList<>();
        // 找出新增的标签
        for (DlDoctorLabelHistoryEntity nowEntity : nowHistoryList) {
            boolean nowHas = false;
            for (DlDoctorLabelHistoryEntity beforeEntity : beforeHistoryList) {
                if(Objects.equals(nowEntity.getDoctorId(), beforeEntity.getDoctorId())){
                    nowHas = true;
                    updateHistoryList.add(nowEntity);
                    break;
                }
            }
            if(!nowHas){
                addHistoryList.add(nowEntity);
            }
        }
        // 找出删除的标签
        for (DlDoctorLabelHistoryEntity beforeEntity : beforeHistoryList) {
            boolean beforeHas = false;
            for (DlDoctorLabelHistoryEntity nowEntity : nowHistoryList) {
                if(Objects.equals(nowEntity.getDoctorId(), beforeEntity.getDoctorId())){
                    beforeHas = true;
                    break;
                }
            }
            if(!beforeHas){
                deleteHistoryList.add(beforeEntity);
            }
        }
        doctorLabelHistoryInsert(addHistoryList);
        doctorLabelHistoryUpdate(updateHistoryList);
        doctorLabelHistoryDelete(deleteHistoryList);
    }

    private List<DlDoctorLabelHistoryEntity> compareResult(List<DlDoctorLabelResultEntity> nowList,
                                                           List<DlDoctorLabelResultEntity> beforeList){
        List<DlDoctorLabelHistoryEntity> compareList = new ArrayList<>();
        List<DlDoctorLabelResultEntity> addResultList = new ArrayList<>();
        List<DlDoctorLabelResultEntity> updateResultList = new ArrayList<>();
        List<DlDoctorLabelResultEntity> deleteResultList = new ArrayList<>();
        // 找出新增的标签
        for (DlDoctorLabelResultEntity nowEntity : nowList) {
            boolean nowHas = false;
            for (DlDoctorLabelResultEntity beforeEntity : beforeList) {
                if(Objects.equals(nowEntity.getDoctorId(), beforeEntity.getDoctorId())){
                    nowHas = true;
                    updateResultList.add(nowEntity);
                    break;
                }
            }
            if(!nowHas){
                addResultList.add(nowEntity);
                compareList.add(buildHistoryEntity(nowEntity, LabelConstant.OPERATE_TYPE_ADD));
            }
        }
        // 找出删除的标签
        for (DlDoctorLabelResultEntity beforeEntity : beforeList) {
            boolean beforeHas = false;
            for (DlDoctorLabelResultEntity nowEntity : nowList) {
                if(Objects.equals(nowEntity.getDoctorId(), beforeEntity.getDoctorId())){
                    beforeHas = true;
                    break;
                }
            }
            if(!beforeHas){
                deleteResultList.add(beforeEntity);
                compareList.add(buildHistoryEntity(beforeEntity, LabelConstant.OPERATE_TYPE_DEL));
            }
        }
        doctorLabelResultInsert(addResultList);
        doctorLabelResultUpdate(updateResultList);
        doctorLabelResultDelete(deleteResultList);
        return compareList;
    }

    private DlDoctorLabelHistoryEntity buildHistoryEntity(DlDoctorLabelResultEntity doctorLabelResultEntity,
                                                          Integer operation){
        DlDoctorLabelHistoryEntity dlDoctorLabelHistoryEntity = new DlDoctorLabelHistoryEntity();
        dlDoctorLabelHistoryEntity.setLabelId(doctorLabelResultEntity.getLabelId());
        dlDoctorLabelHistoryEntity.setDoctorId(doctorLabelResultEntity.getDoctorId());
        dlDoctorLabelHistoryEntity.setDoctorName(doctorLabelResultEntity.getDoctorName());
        dlDoctorLabelHistoryEntity.setOperation(operation);
        dlDoctorLabelHistoryEntity.setOperatedAt(new Date());
        dlDoctorLabelHistoryEntity.setOperatedById("-1");
        dlDoctorLabelHistoryEntity.setOperatedByName("system");
        return dlDoctorLabelHistoryEntity;
    }

    private void doctorLabelResultInsert(List<DlDoctorLabelResultEntity> resultEntityList){
        if(CollectionUtils.isEmpty(resultEntityList)){
            return;
        }
        dlDoctorLabelResultMapper.batchInsertList(resultEntityList);
//        this.saveBatch(resultEntityList);
    }

    private void doctorLabelResultUpdate(List<DlDoctorLabelResultEntity> resultEntityList){
        if(CollectionUtils.isEmpty(resultEntityList)){
            return;
        }
        dlDoctorLabelResultMapper.batchUpdateList(resultEntityList);
//        this.updateBatchById(resultEntityList);
    }

    private void doctorLabelResultDelete(List<DlDoctorLabelResultEntity> resultEntityList){
        if(CollectionUtils.isEmpty(resultEntityList)){
            return;
        }
        List<Long> idList = resultEntityList.stream().map(DlDoctorLabelResultEntity::getId).collect(Collectors.toList());
        dlDoctorLabelResultMapper.batchDeleteByIdList(idList);
    }

    private void doctorLabelHistoryInsert(List<DlDoctorLabelHistoryEntity> historyEntityList){
        if(CollectionUtils.isEmpty(historyEntityList)){
            return;
        }
        dlDoctorLabelHistoryMapper.batchInsertList(historyEntityList);
    }


    private void doctorLabelHistoryUpdate(List<DlDoctorLabelHistoryEntity> historyEntityList){
        if(CollectionUtils.isEmpty(historyEntityList)){
            return;
        }
        dlDoctorLabelHistoryMapper.batchUpdateList(historyEntityList);
    }

    private void doctorLabelHistoryDelete(List<DlDoctorLabelHistoryEntity> historyEntityList){
        if(CollectionUtils.isEmpty(historyEntityList)){
            return;
        }
        List<Long> idList = historyEntityList.stream().map(DlDoctorLabelHistoryEntity::getId).collect(Collectors.toList());
        dlDoctorLabelHistoryMapper.batchDeleteByIdList(idList);
    }

    @Override
    public Boolean existByUcDoctorIdAndLabelId(Long ucDoctorId, String labelId) {
        log.info("查询标签下是否存在医生,ucDoctorId:{},labelId:{}", ucDoctorId, labelId);
        Boolean result = Boolean.FALSE;
        if (CharSequenceUtil.isEmpty(labelId) || ObjectUtil.isNull(ucDoctorId)) {
            return result;
        }
        LambdaQueryWrapper<DlDoctorLabelResultEntity> queryWrapper = Wrappers.<DlDoctorLabelResultEntity>lambdaQuery()
                .eq(DlDoctorLabelResultEntity::getUcDoctorId, ucDoctorId)
                .eq(DlDoctorLabelResultEntity::getLabelId, labelId)
                .select(DlDoctorLabelResultEntity::getId);
        return this.count(queryWrapper) > 0;
    }

    @Override
    public Map<Long, Boolean> existByDoctorIdsAndLabelId(SunshineIncomeLabelRequest request) {
        log.info("批量查询标签下是否存在医生request:{}", JSONObject.toJSONString(request));
        List<Long> doctorIds = request.getDoctorIds();
        String labelId = request.getLabelId();
        if (CollectionUtils.isEmpty(doctorIds) || CharSequenceUtil.isEmpty(labelId)) {
            return Collections.emptyMap();
        }
        LambdaQueryWrapper<DlDoctorLabelResultEntity> queryWrapper = Wrappers.<DlDoctorLabelResultEntity>lambdaQuery()
                .in(DlDoctorLabelResultEntity::getDoctorId, doctorIds)
                .eq(DlDoctorLabelResultEntity::getLabelId, labelId)
                .select(DlDoctorLabelResultEntity::getId, DlDoctorLabelResultEntity::getDoctorId);
        List<DlDoctorLabelResultEntity> list = this.list(queryWrapper);
        Map<Long, Boolean> resultMap = doctorIds.stream().collect(
                Collectors.toMap(
                        doctorId -> doctorId,
                        doctorId -> list.stream().anyMatch(entity -> entity.getDoctorId().equals(doctorId))
                ));
        return resultMap;
    }
}
