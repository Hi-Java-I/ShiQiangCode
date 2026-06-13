package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.WorkOrderRuleConfigMapper;
import com.drstrong.health.assistant.entity.WorkOrderRuleConfigEntity;
import com.drstrong.health.assistant.model.response.WorkOrderRuleConfigVO;
import com.drstrong.health.assistant.service.IWorkOrderRuleConfigService;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @author huangpeng
 * @description IWorkOrderRuleConfigServiceImpl
 * @since 2024/11/21
 */
@Service
@Slf4j
public class WorkOrderRuleConfigServiceImpl extends ServiceImpl<WorkOrderRuleConfigMapper, WorkOrderRuleConfigEntity> implements IWorkOrderRuleConfigService {

    @Override
    public List<WorkOrderRuleConfigVO> getRuleListByBusinessType(Integer businessType) {
        if (Objects.isNull(businessType)) {
            return Lists.newArrayList();
        }
        List<WorkOrderRuleConfigEntity> orderRuleConfigEntityList = this.baseMapper.selectList(new LambdaQueryWrapper<WorkOrderRuleConfigEntity>().eq(WorkOrderRuleConfigEntity::getBusinessType, businessType)
                .eq(WorkOrderRuleConfigEntity::getDelFlag, DelFlagEnum.NO.getValue()).orderByAsc(WorkOrderRuleConfigEntity::getId));
        return BeanUtil.copyToList(orderRuleConfigEntityList, WorkOrderRuleConfigVO.class);
    }
}
