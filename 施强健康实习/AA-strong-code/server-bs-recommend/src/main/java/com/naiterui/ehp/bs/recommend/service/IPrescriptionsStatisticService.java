package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bp.domain.PrescriptionsStatistic;
import com.naiterui.ehp.bp.support.exception.BusinessException;

/**
 * 处方药品统计排序表
 *
 * @author xushaohua
 * @date 2021-11-01 16:50:20
 */
public interface IPrescriptionsStatisticService extends IService<PrescriptionsStatistic>{

    void prescriptionsStatistic() throws BusinessException;
}