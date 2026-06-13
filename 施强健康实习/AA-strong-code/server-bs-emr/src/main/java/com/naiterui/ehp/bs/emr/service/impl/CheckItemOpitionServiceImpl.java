package com.naiterui.ehp.bs.emr.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.emr.entity.mysql.CheckItemOpition;
import com.naiterui.ehp.bs.emr.mapper.CheckItemOpitionMapper;
import com.naiterui.ehp.bs.emr.service.ICheckItemOpitionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * <p>
 * 检查单指标 选项表 服务实现类
 * </p>
 *
 * @author cf
 * @since 2022-03-21
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class CheckItemOpitionServiceImpl extends ServiceImpl<CheckItemOpitionMapper, CheckItemOpition> implements ICheckItemOpitionService {
    @Resource
    private CheckItemOpitionMapper checkItemOpitionMapper;



}
