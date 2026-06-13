package com.drstrong.health.user.service.scale.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.user.dao.ScaleCenterTemplateMapper;
import com.drstrong.health.user.entity.scale.ScaleCenterTemplateEntity;
import com.drstrong.health.user.service.scale.IScaleCenterTemplateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @Author Zan
 * @Create 2025/9/16 14:13
 * @ClassName: ScaleCenterTemplateServiceImpl
 * @Description : 量表中心关联模板ServiceImpl
 */
@Service
@Slf4j
public class ScaleCenterTemplateServiceImpl extends ServiceImpl<ScaleCenterTemplateMapper, ScaleCenterTemplateEntity> implements IScaleCenterTemplateService {
}
