package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.cure.entity.ConsultBill;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.entity.CureConsultOrder;

/**
 * <p>
 * 账单信息表 服务类
 * </p>
 *
 * @author lixing
 * @since 2021-10-12
 */
public interface IConsultBillService extends IService<ConsultBill> {

    /**
     * 生成问诊账单
     * @param consult
     * @param cureConsultOrder
     * @return
     */
    boolean createByConsultAndConsultOrder(CureConsult consult, CureConsultOrder cureConsultOrder);
}
