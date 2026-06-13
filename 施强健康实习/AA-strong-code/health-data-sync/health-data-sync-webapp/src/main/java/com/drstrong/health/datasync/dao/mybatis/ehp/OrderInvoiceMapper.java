package com.drstrong.health.datasync.dao.mybatis.ehp;


import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.ehp.entity.OrderInvoiceDO;

/**
 * @author liuqiuyi
 * @date 2022/11/11 15:36
 */
@DS(DsName.EHP)
public interface OrderInvoiceMapper extends BaseMapper<OrderInvoiceDO> {
}
