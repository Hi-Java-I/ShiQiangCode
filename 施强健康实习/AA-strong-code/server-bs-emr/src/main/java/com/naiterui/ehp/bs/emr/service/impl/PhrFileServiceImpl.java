package com.naiterui.ehp.bs.emr.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.emr.entity.mysql.PhrFile;
import com.naiterui.ehp.bs.emr.mapper.PhrFileMapper;
import com.naiterui.ehp.bs.emr.service.IPhrFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * <p>
 * 健康档案相关 文件表 服务实现类
 * </p>
 *
 * @author cf
 * @since 2022-03-21
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class PhrFileServiceImpl extends ServiceImpl<PhrFileMapper, PhrFile> implements IPhrFileService {
    @Resource
    private PhrFileMapper phrFileMapper;



}
