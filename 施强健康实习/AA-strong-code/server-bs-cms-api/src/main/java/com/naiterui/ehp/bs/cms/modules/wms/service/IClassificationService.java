package com.naiterui.ehp.bs.cms.modules.wms.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Classification;

/**
 * 基础分类
 */
public interface IClassificationService extends IService<Classification> {

    List<Classification> getList(int type);
}
