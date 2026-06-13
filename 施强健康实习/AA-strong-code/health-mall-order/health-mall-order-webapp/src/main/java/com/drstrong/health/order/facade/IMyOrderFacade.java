package com.drstrong.health.order.facade;

import cn.strong.common.base.Page;
import com.drstrong.health.order.dao.mysql.query.OrderQuery;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.model.vo.MyOrderVO;
import com.drstrong.health.order.model.vo.OrderBaseVO;
import com.naiterui.ehp.bp.bo.b2c.mall.OrderNumVO;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;

import java.util.List;
import java.util.Map;

/**
 * @ClassName: MyOrderFacade
 * @Author:fant
 * @Description: 小程序我的订单facade
 * @Date:Create in 10:01 2021/12/10
 * @version: v1.0
 */
public interface IMyOrderFacade {

    /**
     * 获取不同状态得订单列表
     *
     * @param orderStatus 订单状态 0:全部，1：待付款；2：待发货；3：待收货；4：已取消
     * @return
     */
    List<MyOrderVO> getMyOrderList(Integer orderStatus, Long userId, Page<MyOrderVO> page);

    /**
     * 商城获取我的订单明细
     *
     * @param orderSn 订单编号
     */
    OrderBaseVO getMyOrderDetail(String orderSn);

    /**
     * 获取待付款和待发货的个数，包含b2c的个数
     *
     * @param userId
     * @return
     */
    OrderNumVO getOrderNum(Long userId);

    void getSubOtherList(List<MyOrderVO> resultList, Map<String, List<OrderItemDO>> orderSnAndOrderItemListMap, List<OrderDO> subOrderList);

    List<MyOrderVO> getMyAllOrCancelOrderList(OrderQuery orderQuery, Page<MyOrderVO> page);

    Map<String, PrescriptionSimpleInstanceBO> generateAgreementMap(List<String> keys);
    
    /**
     * 根据医生ID和患者ID查询关联订单
     * 
     * @param ucDoctorId 医生ID
     * @param ucPatientId 患者ID
     * @return 订单信息
     */
    MyOrderVO getDoctorPatientOrder(Long ucDoctorId, Long ucPatientId);
}