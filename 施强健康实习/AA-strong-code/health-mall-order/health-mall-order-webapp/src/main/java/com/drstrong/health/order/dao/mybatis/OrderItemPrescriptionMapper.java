package com.drstrong.health.order.dao.mybatis;

import cn.strong.mybatis.plus.extend.CustomBaseMapper;
import com.drstrong.health.order.model.dto.SkuPrescriptionDTO;
import com.drstrong.health.order.model.entity.OrderItemPrescriptionDO;
import com.drstrong.health.order.model.vo.OrderReceiptedVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 订单明细扩展表：子订单中order与处方的关联表
 * </p>
 *
 */
public interface OrderItemPrescriptionMapper extends CustomBaseMapper<OrderItemPrescriptionDO> {
    /**
     * @param PrescriptionSnList 处方编号
     * @return 处方+skuCode+实付金额 信息
     */
    List<SkuPrescriptionDTO> getSkuPrescriptionByPrescriptionSnList(@Param("PrescriptionSnList") List<String> PrescriptionSnList);

    /**
     * 根据子处方实例编号查询已收货信息
     *
     * @param instanceSns
     * @return
     */
    List<OrderReceiptedVO> listReceiptedByInstanceSns(@Param("instanceSns") List<String> instanceSns);
}
