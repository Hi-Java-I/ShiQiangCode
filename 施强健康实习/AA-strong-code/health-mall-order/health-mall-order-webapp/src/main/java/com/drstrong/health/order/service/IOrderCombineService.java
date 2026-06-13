package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.dao.mysql.query.OrderCombineQuery;
import com.drstrong.health.order.model.entity.OrderCombineDO;
import com.drstrong.health.order.model.old.order.OrderPaidByOthersInfoVO;
import com.drstrong.health.order.model.request.OrderListRequest;
import com.drstrong.health.order.model.request.UpdateOrderAddressRequest;
import com.drstrong.health.order.model.request.invoice.InvoiceBuildRequest;
import com.drstrong.health.order.model.request.order.QueryOrderExtendRequest;
import com.drstrong.health.order.model.response.UpdateOrderAddressResp;
import com.drstrong.health.order.model.response.invoice.InvoiceBuildResponse;
import com.drstrong.health.order.model.response.order.OrderExtendResponse;
import com.drstrong.health.order.model.response.order.OrderInfoDetailResponse;
import com.drstrong.health.order.model.response.order.OrderListInfoResponse;
import com.drstrong.health.order.model.response.order.UpdateOrderAddressResponse;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.payment.mq.model.PayNotifyBusinessMsg;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * @ClassName: IOrderCombineService
 * @Author:fant
 * @Description: 订单合并处理服务接口
 * @Date:Create in 20:47 2022/8/4
 * @version: v2.0
 */

public interface IOrderCombineService extends IService<OrderCombineDO> {

    Page<OrderListInfoResponse> combineOrderList(OrderListRequest orderListRequest);

    OrderInfoDetailResponse getOrderDetail(String orderSn);

    OrderPaidByOthersInfoVO orderPaidByOthers(String orderSn);

    /**
     * 根据条件分页查询
     *
     * @param orderCombineOrderQuery combineOrder查询条件
     * @param page                   分页参数
     * @return
     */
    List<OrderCombineDO> selectPage(OrderCombineQuery orderCombineOrderQuery, Page<?> page);


    /**
     * 患者删除订单
     *
     * @param orderSn
     * @return
     */
    Result combineRemoveOrder(String orderSn);

    /**
     * 订单合并：立即支付
     *
     * @param combineOrderSn 虚拟订单编号
     * @param ip             根据request获取的ip
     * @param token          当前用户的token
     * @return
     */
    OrderSubmitResultVO combinePayNowOrder(String combineOrderSn, Integer originType, String ip, String token, String psnToken);


    /**
     * 根据订单编号查找订单
     *
     * @param combineOrderSn 虚拟订单编号
     * @return
     */
    OrderCombineDO findByOrderSn(String combineOrderSn);

    /**
     * 根据订单编号修改虚拟父订单的状态
     *
     * @param combineOrderSn 虚拟订单编号
     * @param orderStatus    订单状态
     * @param userId         修改人
     * @return
     */
    boolean updateOrderStatusByOrderSn(String combineOrderSn, Integer orderStatus, Long userId);


    /**
     * 自动取消
     *
     * @param combineOrderSn 虚拟订单编号
     * @param userId
     */
    void combineAutoCancel(String combineOrderSn, Long userId);


    /**
     * 合并支付回调逻辑处理
     *
     * @param message 支付回调成功结果对象
     */
    void combinePayCallBack(PayNotifyBusinessMsg message);

    /**
     * 合并用户手动取消
     *
     * @param combineOrderSn 虚拟父订单编号
     * @param userId         用户id
     */
    void combineCustomerCancel(String combineOrderSn, Long userId);

    /**
     * 根据用户ID和订单状态查询订单数量
     *
     * @param userId      当前用户id
     * @param orderStatus 订单状态
     * @return
     */
    Long countByUserIdAndStatus(Long userId, Integer orderStatus);

    /**
     * 根据商城父订单id集合查找虚拟父订单信息
     *
     * @param mallOrderSns 商城父订单ids
     * @return
     */
    List<OrderCombineDO> findByMallOrderSns(Set<String> mallOrderSns);

    String combineGetInvoiceQueryUrl(String orderSn);

    void combineRefundInvoice(String orderSn);

    InvoiceButtonVO combineButton(String orderSn);

    /**
     * 查询新订单虚拟订单号
     *
     * @param orderSn 订单ID
     * @return 虚拟订单号
     */
    OrderCombineDO getByMallSn(String orderSn);

    /**
     * 查询虚拟父订单信息
     * <p/>供应链四期迁移后，老数据之前可能没有父订单，直接去查询oms_order_combine表会报错，所以需要进行兼容处理
     *
     * @param orderSn 订单编号
     * @return 虚拟父订单
     */
    OrderCombineDO getByOrderSnCompatibleOldData(String orderSn);

    OrderCombineDO getByB2cSn(String orderSn);

    /**
     * 根据虚拟父订单号订单信息
     *
     * @param combineOrderSn
     * @return
     */
    OrderCombineDO getByCombineOrderSn(String combineOrderSn);

    List<OrderCombineDO> getByCombineOrderSnList(Set<String> combineOrderSnList);

    /**
     * 获取订单物流信息
     *
     * @param orderSn
     * @return
     */
    Result getOrderLogistics(String orderSn);

    void auditControl(OrderAuditControlVO orderAuditControl);

    void reviewOrder(OrderReviewVO orderReviewVO);


    /**
     * 查询订单扩展信息
     * <p> 用于医保支付信息查询 </>
     *
     * @author liuqiuyi
     * @date 2023/2/12 14:52
     */
    OrderExtendResponse queryOrderExtend(QueryOrderExtendRequest queryOrderExtendRequest);

    /**
     * 申请开票
     *
     * @param invoiceBuildRequest 申请开票请求对象
     * @return
     */
    void combineMeiKeBuildInvoice(InvoiceBuildRequest invoiceBuildRequest);

    /**
     * 获取申请发票需要的信息
     *
     * @param orderSn
     * @return
     */
    InvoiceBuildResponse combineMeiKeBuildInvoiceInfo(String orderSn);


    /**
     * 重新申请开票
     *
     * @param orderSn
     * @return
     */
    InvoiceBuildResponse reApplyMaycurInvoice(String orderSn);

    /**
     * 查询虚拟父订单表,且B2c订单不为空
     *
     * @author liuqiuyi
     * @date 2024/2/18 13:55
     */
    Set<String> getCombineOrderSnByB2cOrderNotNull(LocalDateTime dateStart, LocalDateTime dateEnd, Integer orderStatus);

    String getCombineOrderSnSnByOrderSn(String orderSn);

    void batchCancelOrder(List<String> instanceSnList);

    /**
     * 修改收货地址（患者端）
     *
     * @param request
     * @return
     */
    UpdateOrderAddressResp updatePatientEndAddress(UpdateOrderAddressRequest request);

    /**
     * 修改收货地址列表页
     *
     * @param orderSn 虚拟父订单SN or 子订单SN
     * @return
     */
    UpdateOrderAddressResponse updateAddressList(String orderSn);
}
