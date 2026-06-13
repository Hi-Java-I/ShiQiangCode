package com.naiterui.ehp.bs.emr.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.emr.entity.mysql.ChecklistClinicalDetail;
import com.naiterui.ehp.bs.emr.mapper.ChecklistClinicalDetailMapper;
import com.naiterui.ehp.bs.emr.service.IChecklistClinicalDetailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * <p>
 * 检查单 临观信息相关表 服务实现类
 * </p>
 *
 * @author cf
 * @since 2022-03-21
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class ChecklistClinicalDetailServiceImpl extends ServiceImpl<ChecklistClinicalDetailMapper, ChecklistClinicalDetail> implements IChecklistClinicalDetailService {
    @Resource
    private ChecklistClinicalDetailMapper checklistClinicalDetailMapper;



}
