package com.naiterui.ehp.bs.recommend.remote;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.postsale.PrescriptionPostsaleInfoDTO;
import com.drstrong.health.common.dto.prescription.MedicationDealDTO;
import com.naiterui.ehp.bp.bo.b2c.*;
import com.naiterui.ehp.bp.bo.medication.MedicationDefaultUsageBO;
import com.naiterui.ehp.bp.bo.recommend.chinese.MedicineDetailBO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.vo.*;
import com.naiterui.ehp.bs.recommend.vo.assist.OrderRemindVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author gaoliangliang
 * @date 2019-06-24 14:57
 * @since 1.0.0
 */
//@FeignClient(name = "health-b2c", url = "${ehp.domain.b2c}", configuration = FeignConfiguration.class)
@FeignClient(name = ServiceNameConstants.B2C, configuration = FeignConfiguration.class)
public interface IB2cFeignClient {


    /**
     * 再次求药处方，从购物车清除
     *
     * @param recomId
     * @throws BusinessException
     */
    @Deprecated
    @PostMapping("inner/carts/remove/require/recom")
    void cleanCart(@RequestParam("recomId") Long recomId) throws BusinessException;

    @Deprecated
    @PostMapping("inner/cms/orders/recomAll")
    List<RecomOrderStatusVO> recomOrderStatusAll(@RequestBody Set<Long> recomIds);

    @Deprecated
    @PostMapping("inner/cms/orders/healthAll")
    List<RecomOrderStatusVO> healthOrderStatusAll(@RequestBody Set<Long> recomIds);

    @Deprecated
    @PostMapping("inner/cms/orders/health")
    List<RecomOrderStatusVO> healthOrderStatus(@RequestBody Map<String, Set<Long>> map);

    @Deprecated
    @PostMapping("inner/cms/orders/cancelOrderByRecomId")
    List<RecomOrderStatusVO> cancelOrderByRecomIds(@RequestParam("recomId") Long recomId, @RequestParam("doctorId") Long doctorId);

    /**
     * 根据订单和患者id查询物流信息
     *
     * @param orderId
     * @param userId
     */
    @Deprecated
    @RequestMapping("inner/cms/orders/shipping")
    ShippingInfoVO shipping(@RequestParam("orderId") Long orderId, @RequestParam("userId") Long userId) throws BusinessException;

    /**
     * 查询sku列表
     *
     * @param skuIds
     * @return
     */
    @Deprecated
    @PostMapping("inner/product/list")
    List<ProductBoxBO> productList(@RequestParam("skuIds") String skuIds);

    @Deprecated
    @PostMapping(value = "inner/product/inventory")
    List<ProductInventoryBO> inventory(@RequestParam("goods") String goods, @RequestParam("agencyId") Integer agencyId);

    @PostMapping("b2c/chinese/medicine/mall/getValidByIds")
    List<MedicineDetailBO> getValidByIdsMall(@RequestBody List<Long> ids, @RequestParam Long doctorId, @RequestParam Long ucDoctorId);

    @PostMapping("b2c/chinese/medicine/mall/getByIds")
    List<MedicineDetailBO> getByIdsMall(@RequestBody List<Long> ids, @RequestParam Long doctorId, @RequestParam Long ucDoctorId);

    @GetMapping("b2c/chinese/medicine/doctorConflictList")
    List<ChineseMedicineConflictBO> doctorConflictList();

    @Deprecated
    @PostMapping("inner/product/skuMap")
    Map<Long, ProductSkuBO> getSkuMap(@RequestBody Set<Long> skuIds);

    @Deprecated
    @PostMapping("inner/product/commAttribute")
    Map<String, Object> getCommAttribute(@RequestParam("skuId") Long skuId, @RequestParam("productId") Long productId);

    @Deprecated
    @PostMapping("inner/product/recommendSkuMap")
    Map<Long, RecommendSkuBO> getRecommendSkuMap(@RequestBody Set<Long> skuIds, @RequestParam("agencyId") Integer agencyId);

    @Deprecated
    @PostMapping("inner/product/skuDetailsList")
    List<SkuDetailBO> getSkuDetailsList(@RequestBody List<SkuDetailBO> skuDetails);

    @Deprecated
    @PostMapping("inner/carts/addCart")
    void addCart(@RequestBody AddCartRecomVO addCartRecomVO) throws BusinessException;

    @Deprecated
    @PostMapping("inner/carts/addRecomCarts")
    void addRecomCarts(@RequestBody List<MedicationRecomVO> recomVOS);

    @Deprecated
    @PostMapping("inner/cms/orders/recomOrders")
    List<RecomOrderVO> recomOrders(@RequestBody Set<Long> recomIds);

    @Deprecated
    @GetMapping("orders/getOrderItemProductIds")
    List<OrderItem> getOrderItemProductIds(@RequestParam("orderId") Long orderId);

    @Deprecated
    @GetMapping("orders/getOrderItem")
    OrderItem getOrderItem(@RequestParam("orderItemId") Long orderItemId);

    @Deprecated
    @GetMapping("orders/getRemindOrder")
    OrderRemindVO getRemindOrder(@RequestParam("orderId") Long orderId);

    @PostMapping("orders/pushRecomDept")
    void pushRecomDept(@RequestBody String orderDeptVO);

    @PostMapping("inner/product/getDefaultUsage")
    List<MedicationDefaultUsageBO> getDefaultUsage(@RequestParam("skuIds") String skuIds) throws BusinessException;

    /**
     * 根据处方id查询中药相关信息
     *
     * @param recomId 处方id
     * @return 中药基础信息
     * @author liuqiuyi
     * @date 2022/6/17 14:27
     */
    @GetMapping("inner/order/order/chinese-recom-info")
    OrderChineseRecomInfoVO getOrderChineseRecomInfo(@RequestParam("recomId") Long recomId);

    @Deprecated
    @PostMapping("inner/product/batchGetPMedicineInfo")
    List<SimpleProductMedicineBO> batchGetPMedicineInfo(@RequestBody Set<Long> productIds);

    @PostMapping("/inner/sku/limit/checkLimitOrderWithDoctorIds")
    String checkLimitOrderWithDoctorIds(@RequestParam("ucUserId") Long ucUserId, @RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("skuId") Long skuId, @RequestParam("accountType") Integer accountType, @RequestParam("delta") Integer delta);

    @Deprecated
    @PostMapping("/inner/order/getInitMedicationWesternOrderListByDate")
    List<MedicationDealDTO> getInitMedicationWesternOrderListByDate(@RequestParam("startDate") String startDate, @RequestParam("endDate") String endDate);

    /**
     * 判断GSP是否启用，且包含对应的agencyId
     *
     * @author liuqiuyi
     * @date 2023/9/21 11:31
     */
    @GetMapping("/inner/cms/sku/check/gsp/enable")
    Boolean queryGspIsEnable(@RequestParam("agencyId") Integer agencyId);


    /**
     * 查询sku是否为协定方sku
     *
     * @param skuIds
     */
    @PostMapping("/inner/cms/sku/query-agreement-sku")
    Set<Long> querySkuIsAgreementBySkuIds(@RequestBody Set<Long> skuIds);


    /**
     * 处方售后信息
     *
     * @param recomId
     * @return
     */
    @GetMapping("/inner/cms/postsale/getPrescriptionPostsaleInfo")
    List<PrescriptionPostsaleInfoDTO> getPrescriptionPostsaleInfo(@RequestParam("recomId") Long recomId);
}
