package com.drstrong.health.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.im.entity.DaWorkOrder;
import com.drstrong.health.im.mapper.DaWorkOrderMapper;
import com.drstrong.health.im.service.IDaWorkOrderService;
import org.springframework.stereotype.Service;


@Service
public class DaWorkOrderServiceImpl extends ServiceImpl<DaWorkOrderMapper, DaWorkOrder> implements IDaWorkOrderService {

}