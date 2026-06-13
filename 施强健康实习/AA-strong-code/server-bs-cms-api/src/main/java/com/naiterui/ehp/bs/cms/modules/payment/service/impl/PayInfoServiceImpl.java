package com.naiterui.ehp.bs.cms.modules.payment.service.impl;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.modules.payment.entity.PayInfo;
import com.naiterui.ehp.bs.cms.modules.payment.mapper.PayInfoMapper;
import com.naiterui.ehp.bs.cms.modules.payment.service.IPayInfoService;

@Service
public class PayInfoServiceImpl extends ServiceImpl<PayInfoMapper, PayInfo> implements IPayInfoService {

}
