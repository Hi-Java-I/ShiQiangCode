package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.AdSubTaskRecordDao;
import com.drstrong.health.assistant.entity.AdSubTaskRecord;
import com.drstrong.health.assistant.service.IAdSubTaskRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 日程信息表 服务实现类
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2022-11-22
 */
@Service
@Slf4j
public class AdSubTaskRecordServiceImpl extends ServiceImpl<AdSubTaskRecordDao, AdSubTaskRecord> implements IAdSubTaskRecordService {

    @Override
    public List<AdSubTaskRecord> queryChildrenSubTaskRecordByIds(List<Long> id) {
        if (ObjectUtil.isEmpty(id)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<AdSubTaskRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AdSubTaskRecord::getParentTaskId, id);
        return this.list(wrapper);
    }

    @Override
    public List<AdSubTaskRecord> queryAdSubTaskRecordList(Long workOrderId) {
        if (ObjectUtil.isEmpty(workOrderId)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<AdSubTaskRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdSubTaskRecord::getWorkOrderId, workOrderId);
        return this.list(wrapper);
    }

    @Override
    public Map<Long, Long> batchQueryWorkOrderIdBySubTaskIds(List<Long> subTaskIds) {
        if (CollUtil.isEmpty(subTaskIds)) {
            return MapUtil.empty();
        }
        LambdaQueryWrapper<AdSubTaskRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AdSubTaskRecord::getId, subTaskIds)
                .select(AdSubTaskRecord::getId, AdSubTaskRecord::getWorkOrderId);
        List<AdSubTaskRecord> subTaskRecords = this.list(wrapper);
        if (CollUtil.isEmpty(subTaskRecords)) {
            return MapUtil.empty();
        }
        return subTaskRecords.stream()
                .collect(Collectors.toMap(AdSubTaskRecord::getId, AdSubTaskRecord::getWorkOrderId));
    }
    @Override
    public AdSubTaskRecord queryAdSubTaskRecordById(Long workOrderId) {
        if (ObjectUtil.isEmpty(workOrderId)) {
            return null;
        }
        LambdaQueryWrapper<AdSubTaskRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdSubTaskRecord::getId, workOrderId);
        return this.getOne(wrapper, false);
    }

    @Override
    public List<AdSubTaskRecord> selectAdSubTaskRecordsByReserveIds(List<Long> reserveIds) {
        if (ObjectUtil.isEmpty(reserveIds)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<AdSubTaskRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AdSubTaskRecord::getBusinessId, reserveIds);
        // 添加 parentTaskId 不等于 0 的条件
        wrapper.ne(AdSubTaskRecord::getParentTaskId, 0);
        return this.list(wrapper);
    }

    @Override
    public List<Long> selectWorkOrderIdsByReserveIds(List<Long> reserveIds) {
        if (ObjectUtil.isEmpty(reserveIds)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<AdSubTaskRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(AdSubTaskRecord::getWorkOrderId);
        wrapper.in(AdSubTaskRecord::getBusinessId, reserveIds);

        return this.list(wrapper).stream()
                .map(AdSubTaskRecord::getWorkOrderId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }



}
