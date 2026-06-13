package com.naiterui.ehp.bs.cms.modules.activity.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bp.domain.activity.ActivityCyclePlanItem;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.activity.mapper.ActivityCyclePlanItemMapper;
import com.naiterui.ehp.bs.cms.modules.activity.service.ActivityCyclePlanItemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@DS(DsName.EHP)
@Slf4j
public class ActivityCyclePlanItemServiceImpl extends ServiceImpl<ActivityCyclePlanItemMapper, ActivityCyclePlanItem> implements ActivityCyclePlanItemService {


}
