package com.naiterui.ehp.bs.patient.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.PatientNoticeRecordCommonRequest;
import com.drstrong.health.common.request.PatientNoticeRecordListRequest;
import com.drstrong.health.common.response.PatientNoticeRecordResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.naiterui.ehp.bs.patient.domain.PatientNoticeRecord;
import com.naiterui.ehp.bs.patient.domain.PatientNoticeRecordContent;
import com.naiterui.ehp.bs.patient.mapper.PatientNoticeRecordMapper;
import com.naiterui.ehp.bs.patient.service.PatientNoticeRecordContentService;
import com.naiterui.ehp.bs.patient.service.PatientNoticeRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 患者通知记录Service实现类
 */
@Slf4j
@Service
public class PatientNoticeRecordServiceImpl extends ServiceImpl<PatientNoticeRecordMapper, PatientNoticeRecord> implements PatientNoticeRecordService {

    @Autowired
    private PatientNoticeRecordContentService patientNoticeRecordContentService;

    @Override
    public PageResult<PatientNoticeRecordResponse> listPatientNoticeRecord(PatientNoticeRecordListRequest request) {

        // 1. 构建分页查询条件
        Page<PatientNoticeRecord> pageResult = this.commonPagePatientNoticeRecord(request);

        // 2. 数据转换（实体列表 → 响应列表）
        List<PatientNoticeRecordResponse> recordResponses = transEntityToResponse(pageResult.getRecords());

        // 3. 封装分页结果
        return new PageResult<>(recordResponses, (int) pageResult.getTotal(), request.getPageSize(), request.getPageNo());
    }

    @Override
    public List<PatientNoticeRecordResponse> listScrollPatientNoticeRecord(Long ucUserId) {
        if (ucUserId == null) {
            return Collections.emptyList();
        }
        // 查询所有未读消息
        PatientNoticeRecordListRequest request = new PatientNoticeRecordListRequest().setOwnerUcUserId(ucUserId).setReadFlag(YesNoEnum.NO.getValue());
        List<PatientNoticeRecord> result = this.commonListPatientNoticeRecord(request);

        if (CollectionUtil.isEmpty(result)) {
            // 如果全都已读  则查询最近一条已读消息
            result = this.commonListPatientNoticeRecord(new PatientNoticeRecordListRequest().setOwnerUcUserId(ucUserId).setReadFlag(YesNoEnum.YES.getValue()).setLimit(1));
        }

        return this.transEntityToResponse(result);
    }

    @Override
    public PatientNoticeRecordResponse detailPatientNoticeRecord(Long patientNoticeRecordId) {
        // 1. 参数校验
        AssertUtils.notTrue(patientNoticeRecordId == null || patientNoticeRecordId <= 0, "参数异常");

        // 2. 查询实体
        PatientNoticeRecord record = this.getById(patientNoticeRecordId);
        AssertUtils.notTrue(record == null, "通知记录不存在或已删除");

        // 3. 转换并返回
        return transEntityToResponse(Collections.singletonList(record)).get(0);
    }

    @Override
    public Integer readPatientNoticeRecord(PatientNoticeRecordCommonRequest request) {
        // 参数校验及权限
        PatientNoticeRecord record = this.getById(request.getPatientNoticeRecordId());
        AssertUtils.notTrue(record == null, "通知记录不存在或已删除");

        // 患者自己才能已读
        AssertUtils.notTrue(!record.getOwnerUcUserId().equals(request.getCurrentUcUserId()) || !AccountTypeEnum.isPatient(request.getCurrentRole()), "无权操作该通知记录");

        // 如果已读直接返回
        if (Objects.equals(record.getReadFlag(), YesNoEnum.YES.getValue())) {
            log.info("已读消息 不需要重复处理 request={}", request);
            return 0;
        }

        // 未读  执行更新（设置已读标志和已读时间）
        boolean update = updateReadFlag(request);
        return update ? 1 : 0;
    }

    @Override
    public Integer readAllPatientNoticeRecord(PatientNoticeRecordCommonRequest request) {
        // 参数校验及权限  患者才能操作
        AssertUtils.notTrue(request.getCurrentUcUserId() == null || !AccountTypeEnum.isPatient(request.getCurrentRole()), "无权操作该通知记录");

        // 查询未读消息数量  没有未读则直接返回
        Integer count = this.commonCountPatientNoticeRecord(new PatientNoticeRecordListRequest().setOwnerUcUserId(request.getCurrentUcUserId()).setReadFlag(YesNoEnum.NO.getValue()));
        if (count == 0) {
            log.info("没有未读消息 直接结束 request={}", request);
            return 0;
        }

        // 执行更新未读消息（设置已读标志和已读时间）
        updateReadAllNotice(request);
        return count;
    }


    @Override
    public List<PatientNoticeRecord> commonListPatientNoticeRecord(PatientNoticeRecordListRequest request) {
        if (request == null) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<PatientNoticeRecord> commonQuery = buildCommonQueryWrapper(request);
        return this.list(commonQuery.orderByDesc(PatientNoticeRecord::getId)
                .last("limit " + (request.getLimit() == null ? PatientNoticeRecordListRequest.DEFAULT_LIMIT_MAX_SIZE : request.getLimit()))
        );
    }

    @Override
    public Page<PatientNoticeRecord> commonPagePatientNoticeRecord(PatientNoticeRecordListRequest request) {
        if (request == null) {
            return new Page<>();
        }
        LambdaQueryWrapper<PatientNoticeRecord> commonQuery = buildCommonQueryWrapper(request);
        return this.page(new Page<>(request.getPageNo(), request.getPageSize()), commonQuery.orderByDesc(PatientNoticeRecord::getId));
    }

    private LambdaQueryWrapper<PatientNoticeRecord> buildCommonQueryWrapper(PatientNoticeRecordListRequest request) {
        return Wrappers.<PatientNoticeRecord>lambdaQuery()
                .in(CollectionUtil.isNotEmpty(request.getPatientNoticeRecordIds()), PatientNoticeRecord::getId, request.getPatientNoticeRecordIds())
                .eq(request.getNoticeType() != null, PatientNoticeRecord::getNoticeType, request.getNoticeType())
                .eq(request.getReadFlag() != null, PatientNoticeRecord::getReadFlag, request.getReadFlag())
                .eq(request.getOwnerUcUserId() != null, PatientNoticeRecord::getOwnerUcUserId, request.getOwnerUcUserId());
    }

    @Override
    public List<PatientNoticeRecordResponse> transEntityToResponse(List<PatientNoticeRecord> result) {
        if (CollectionUtil.isEmpty(result)) {
            return Collections.emptyList();
        }
        List<PatientNoticeRecordResponse> responses = BeanUtil.copyToList(result, PatientNoticeRecordResponse.class);
        fillPatientNoticeContentResponse(responses);
        return responses;
    }

    private void fillPatientNoticeContentResponse(List<PatientNoticeRecordResponse> responses) {
        // 补充查询 content的内容
        Set<Long> contentIds = responses.stream().map(PatientNoticeRecordResponse::getContentId).collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(contentIds)) {
            List<PatientNoticeRecordContent> patientNoticeRecordContents = patientNoticeRecordContentService.listByIds(contentIds);
            // 根据id处理成map
            Map<Long, PatientNoticeRecordContent> contentMap = patientNoticeRecordContents.stream().collect(Collectors.toMap(PatientNoticeRecordContent::getId, v -> v));
            // responses 分别设置值
            responses.forEach(i -> setContentByContentId(i, contentMap.get(i.getContentId())));
        }
    }

    private void setContentByContentId(PatientNoticeRecordResponse response, PatientNoticeRecordContent patientNoticeRecordContent) {
        if (patientNoticeRecordContent != null) {
            response.setContent(patientNoticeRecordContent.getContent());
        }
    }

    @Override
    public Integer commonCountPatientNoticeRecord(PatientNoticeRecordListRequest request) {
        LambdaQueryWrapper<PatientNoticeRecord> commonQuery = buildCommonQueryWrapper(request);
        return this.count(commonQuery);
    }

    private boolean updateReadFlag(PatientNoticeRecordCommonRequest request) {
        return this.update(Wrappers.<PatientNoticeRecord>lambdaUpdate()
                .eq(PatientNoticeRecord::getId, request.getPatientNoticeRecordId())
                .set(PatientNoticeRecord::getReadFlag, YesNoEnum.YES.getValue())
                .set(PatientNoticeRecord::getChangedBy, request.getCurrentUcUserId())
                .set(PatientNoticeRecord::getReadTime, new Date()));
    }

    private void updateReadAllNotice(PatientNoticeRecordCommonRequest request) {
        this.update(Wrappers.<PatientNoticeRecord>lambdaUpdate()
                .eq(PatientNoticeRecord::getOwnerUcUserId, request.getCurrentUcUserId())
                .eq(PatientNoticeRecord::getReadFlag, YesNoEnum.NO.getValue())
                .set(PatientNoticeRecord::getReadFlag, YesNoEnum.YES.getValue())
                .set(PatientNoticeRecord::getChangedBy, request.getCurrentUcUserId())
                .set(PatientNoticeRecord::getReadTime, new Date()));
    }
}