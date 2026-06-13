package com.drstrong.health.cure.service.cure;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.cure.entity.ConsultFeeConfigDetail;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/11/15 11:17
 * @ClassName: IConsultFeeConfigDetailService
 * @Description : 医患图文咨询费详情service
 */
public interface IConsultFeeConfigDetailService extends IService<ConsultFeeConfigDetail> {

    /**
     * 根据问诊ID查询医患图文咨询费详情
     *
     * @param consultIdList
     * @return
     */
    List<ConsultFeeConfigDetail> listByConsultIdList(List<Long> consultIdList);
}
