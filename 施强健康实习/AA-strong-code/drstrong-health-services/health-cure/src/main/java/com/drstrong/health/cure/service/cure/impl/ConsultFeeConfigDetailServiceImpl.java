package com.drstrong.health.cure.service.cure.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.cure.entity.ConsultFeeConfigDetail;
import com.drstrong.health.cure.mapper.ConsultFeeConfigDetailMapper;
import com.drstrong.health.cure.service.cure.IConsultFeeConfigDetailService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/11/15 11:17
 * @ClassName: ConsultFeeConfigDetailServiceImpl
 * @Description : 医患图文咨询费详情serviceImpl
 */
@Service
@Slf4j
public class ConsultFeeConfigDetailServiceImpl extends ServiceImpl<ConsultFeeConfigDetailMapper, ConsultFeeConfigDetail> implements IConsultFeeConfigDetailService {

    @Override
    public List<ConsultFeeConfigDetail> listByConsultIdList(List<Long> consultIdList) {
        if (CollectionUtil.isEmpty(consultIdList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ConsultFeeConfigDetail> wrapper = Wrappers.<ConsultFeeConfigDetail>lambdaQuery()
                .in(ConsultFeeConfigDetail::getConsultId, consultIdList)
                .eq(ConsultFeeConfigDetail::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }
}
