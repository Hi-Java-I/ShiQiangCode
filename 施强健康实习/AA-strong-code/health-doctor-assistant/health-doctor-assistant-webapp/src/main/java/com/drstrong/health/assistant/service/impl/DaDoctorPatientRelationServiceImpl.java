package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.dao.DaDoctorPatientRelationDao;
import com.drstrong.health.assistant.dto.DoctorAssistantAndDoctorPatientRelationDealDTO;
import com.drstrong.health.assistant.entity.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.feign.pro.LeTaoOrgCenterFeignPlus;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.service.IDaDoctorPatientRelationService;
import com.drstrong.health.assistant.service.IExitGroupService;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.WorkOrderStateTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 健管-医患关联表 服务实现类
 * </p>
 *
 * @author liping
 * @since 2023-11-21
 */
@Slf4j
@Service
public class DaDoctorPatientRelationServiceImpl extends ServiceImpl<DaDoctorPatientRelationDao, DaDoctorPatientRelationEntity> implements IDaDoctorPatientRelationService {

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private LeTaoOrgCenterFeignPlus leTaoOrgCenterFeignPlus;

    @Resource
    private DaDoctorPatientRelationDao daDoctorPatientRelationDao;

    @Resource
    private IExitGroupService exitGroupService;

    @Override
    public void checkAndAddRelation(DoctorAssistantAndDoctorPatientRelationDealDTO dto) {
        if (Boolean.TRUE.equals(checkRelationIsExist(dto))) {
            return;
        }
        DaDoctorPatientRelationEntity entity = buildDaDoctorPatientRelationEntity(dto);
        daDoctorPatientRelationDao.insert(entity);
    }

    private DaDoctorPatientRelationEntity buildDaDoctorPatientRelationEntity(DoctorAssistantAndDoctorPatientRelationDealDTO dto) {
        DaDoctorPatientRelationEntity entity = new DaDoctorPatientRelationEntity();
        entity.setDoctorAssistantLetaoUserId(dto.getDoctorAssistantLetaoUserId());
        entity.setDoctorAssistantUcUserId(dto.getDoctorAssistantUcUserId());
        entity.setUcDoctorId(dto.getUcDoctorId());
        entity.setUcPatientId(dto.getUcPatientId());
        return entity;
    }

    @Override
    public void removeRelation(List<DoctorAssistantAndDoctorPatientRelationDealDTO> list) {
        log.info("removeRelation 解除关联关系list为：{}", list);
        if (CollUtil.isEmpty(list)) {
            return;
        }
        Map<Long, List<DoctorAssistantAndDoctorPatientRelationDealDTO>> map = list.stream().collect(Collectors.groupingBy(DoctorAssistantAndDoctorPatientRelationDealDTO::getDoctorAssistantUcUserId));
        for (Long doctorAssistantUcUserId : map.keySet()) {
            LambdaQueryWrapper<DaDoctorPatientRelationEntity> queryWrapper = Wrappers.<DaDoctorPatientRelationEntity>lambdaQuery()
                    .eq(DaDoctorPatientRelationEntity::getDoctorAssistantUcUserId, doctorAssistantUcUserId)
                    .eq(DaDoctorPatientRelationEntity::getDeleteFlag, YesNoEnum.NO.getValue());
            List<DaDoctorPatientRelationEntity> entityList = daDoctorPatientRelationDao.selectList(queryWrapper);
            List<DoctorAssistantAndDoctorPatientRelationDealDTO> dtoList = map.get(doctorAssistantUcUserId);
            List<DaDoctorPatientRelationEntity> matchedList = entityList.stream()
                    .filter(entity -> dtoList.stream()
                            .anyMatch(dto -> Objects.equals(entity.getUcDoctorId(), dto.getUcDoctorId()) && Objects.equals(entity.getUcPatientId(), dto.getUcPatientId())))
                    .collect(Collectors.toList());
            List<Long> idList = matchedList.stream().map(DaDoctorPatientRelationEntity::getId).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(idList)) {
                log.info("checkAndRemoveRelation 批量解除操作id为：{}", idList);
                this.update(new LambdaUpdateWrapper<DaDoctorPatientRelationEntity>()
                        .in(DaDoctorPatientRelationEntity::getId, idList)
                        .set(DaDoctorPatientRelationEntity::getDeleteFlag, YesNoEnum.YES.getValue()));
            }
        }
    }

    @Override
    public Boolean checkIsLastRelationWorkOrder(Long workOrderId, Long ucDoctorId, Long ucPatientId, String erpId) {
        Boolean flag = Boolean.TRUE;
        Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(erpId);
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setState(WorkOrderStateTypeEnum.DOING.getCode());
        req.setBelongUserId(letaoUserId);
        List<WorkOrderInfoResp> respList = workOrderCenterFeignPlus.queryList(req);
        if (CollUtil.isEmpty(respList)) {
            return flag;
        }
        for (WorkOrderInfoResp workOrder : respList) {
            HealthExtraInfo info = JSON.parseObject(workOrder.getExtraInfo(), HealthExtraInfo.class);
            if (Objects.equals(info.getUcDoctorId(), ucDoctorId) && Objects.equals(info.getUcPatientId(), ucPatientId)
                    && !Objects.equals(workOrder.getId(), workOrderId)) {
                flag = Boolean.FALSE;
                break;
            }
        }
        return flag;
    }

    @Override
    public List<Long> getRelationUcUserIdListByUcUserId(Long ucUserId) {
        LambdaQueryWrapper<DaDoctorPatientRelationEntity> queryWrapper = Wrappers.<DaDoctorPatientRelationEntity>lambdaQuery()
                .eq(DaDoctorPatientRelationEntity::getDeleteFlag, YesNoEnum.NO.getValue());
        List<DaDoctorPatientRelationEntity> entityList = daDoctorPatientRelationDao.selectList(queryWrapper);
        List<DaDoctorPatientRelationEntity> userRelationList = entityList.stream().filter(item -> Objects.equals(item.getDoctorAssistantUcUserId(), ucUserId)).collect(Collectors.toList());
        return entityList.stream().filter(relation -> userRelationList.stream().anyMatch(item -> Objects.equals(relation.getUcDoctorId(), item.getUcDoctorId()) && Objects.equals(relation.getUcPatientId(), item.getUcPatientId()))).map(DaDoctorPatientRelationEntity::getDoctorAssistantUcUserId).collect(Collectors.toList());
    }

    @Override
    public List<DaDoctorPatientRelationEntity> getRelationEntityListByLetaoUserIdList(List<Long> letaoUserIdList) {
        //根据工单规则查询是否存在对应需要失效的工单
        LambdaQueryWrapper<DaDoctorPatientRelationEntity> quaryWrapper = Wrappers.<DaDoctorPatientRelationEntity>lambdaQuery()
                .in(DaDoctorPatientRelationEntity::getDoctorAssistantLetaoUserId, letaoUserIdList)
                .eq(DaDoctorPatientRelationEntity::getDeleteFlag, YesNoEnum.NO.getValue());
        return daDoctorPatientRelationDao.selectList(quaryWrapper);
    }

    @Override
    public List<DaDoctorPatientRelationEntity> getRelationEntityListByUcUserIdList(List<Long> ucUserIdList) {
        LambdaQueryWrapper<DaDoctorPatientRelationEntity> queryWrapper = Wrappers.<DaDoctorPatientRelationEntity>lambdaQuery()
                .in(DaDoctorPatientRelationEntity::getDoctorAssistantUcUserId, ucUserIdList)
                .eq(DaDoctorPatientRelationEntity::getDeleteFlag, YesNoEnum.NO.getValue());
        return daDoctorPatientRelationDao.selectList(queryWrapper);
    }

    @Override
    public DaDoctorPatientRelationEntity getRelationByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId) {
        LambdaQueryWrapper<DaDoctorPatientRelationEntity> queryWrapper = Wrappers.<DaDoctorPatientRelationEntity>lambdaQuery()
                .eq(DaDoctorPatientRelationEntity::getUcDoctorId, ucDoctorId == null ? 0 : ucDoctorId)
                .eq(DaDoctorPatientRelationEntity::getUcPatientId, ucPatientId == null ? 0 : ucPatientId)
                .eq(DaDoctorPatientRelationEntity::getDeleteFlag, YesNoEnum.NO.getValue())
                .orderByDesc(DaDoctorPatientRelationEntity::getId)
                .last("limit 1");
        return daDoctorPatientRelationDao.selectOne(queryWrapper);
    }

    private Boolean checkRelationIsExist(DoctorAssistantAndDoctorPatientRelationDealDTO dto) {
        LambdaQueryWrapper<DaDoctorPatientRelationEntity> queryWrapper = Wrappers.<DaDoctorPatientRelationEntity>lambdaQuery()
                .eq(DaDoctorPatientRelationEntity::getDoctorAssistantLetaoUserId, dto.getDoctorAssistantLetaoUserId())
                .eq(DaDoctorPatientRelationEntity::getUcDoctorId, dto.getUcDoctorId() == null ? 0 : dto.getUcDoctorId())
                .eq(DaDoctorPatientRelationEntity::getUcPatientId, dto.getUcPatientId() == null ? 0 : dto.getUcPatientId())
                .eq(DaDoctorPatientRelationEntity::getDeleteFlag, YesNoEnum.NO.getValue())
                .last("limit 1");
        DaDoctorPatientRelationEntity entity = daDoctorPatientRelationDao.selectOne(queryWrapper);
        if (entity == null) {
            log.info("checkRelationIsExist 当前健管医患不存在关联关系，需要新增：{}", dto);
            return Boolean.FALSE;
        } else {
            log.info("checkRelationIsExist 当前健管医患已经存在关联关系，不需要新增：{}", dto);
            return Boolean.TRUE;
        }
    }

}
