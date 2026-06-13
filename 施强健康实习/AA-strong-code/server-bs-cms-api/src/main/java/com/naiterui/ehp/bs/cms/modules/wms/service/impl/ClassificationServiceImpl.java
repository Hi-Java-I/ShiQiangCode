package com.naiterui.ehp.bs.cms.modules.wms.service.impl;

import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.common.constants.CacheConstants;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Classification;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.ClassificationMapper;
import com.naiterui.ehp.bs.cms.modules.wms.service.IClassificationService;

/**
 * 基础分类
 */
@Service
public class ClassificationServiceImpl extends ServiceImpl<ClassificationMapper, Classification> implements IClassificationService {

    @Override
    @Cacheable(value = CacheConstants.CLASSIFICATION, key = "#type")
    public List<Classification> getList(int type) {
        List<Classification> list = this.baseMapper.getByType(type);
        return BaseTree.listToTree(list);
    }

}
