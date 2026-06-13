package com.naiterui.ehp.bs.emr.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.emr.entity.mysql.ChecklistItem;
import com.naiterui.ehp.bs.emr.mapper.ChecklistItemMapper;
import com.naiterui.ehp.bs.emr.service.IChecklistItemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * <p>
 * 检查单对应检查指标 服务实现类
 * </p>
 *
 * @author cf
 * @since 2022-03-21
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class ChecklistItemServiceImpl extends ServiceImpl<ChecklistItemMapper, ChecklistItem> implements IChecklistItemService {
    @Resource
    private ChecklistItemMapper checklistItemMapper;



}
