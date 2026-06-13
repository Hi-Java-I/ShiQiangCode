package com.naiterui.ehp.bs.emr.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.emr.entity.mysql.ChecklistItemValue;
import com.naiterui.ehp.bs.emr.mapper.ChecklistItemValueMapper;
import com.naiterui.ehp.bs.emr.service.IChecklistItemValueService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * <p>
 * 检查项值 服务实现类
 * </p>
 *
 * @author cf
 * @since 2022-03-21
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class ChecklistItemValueServiceImpl extends ServiceImpl<ChecklistItemValueMapper, ChecklistItemValue> implements IChecklistItemValueService {
    @Resource
    private ChecklistItemValueMapper checklistItemValueMapper;



}
