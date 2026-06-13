package com.naiterui.ehp.bs.cms.modules.oms.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.postsale.model.dto.PostsaleExcelDTO;
import com.drstrong.health.postsale.model.request.PostsaleListRequest;
import com.naiterui.ehp.bp.bo.payment.NotifyBusinessRefundBO;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.mall.entity.PostSale;
import com.naiterui.ehp.bs.cms.modules.mall.vo.*;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@DS(DsName.EHP)
public interface PostSaleOrderMapper extends BaseMapper<PostSale> {

    /**
     * 根据订单编号展示退款信息
     */
    @Transactional(readOnly = true)
    PostSaleVO getByOrderId(@Param("orderId") Long orderId);
    /**
     * 根据订单编号展示订单明细
     */
    @Transactional(readOnly = true)
    List<PostSaleItemVO> getOrderItem(@Param("orderId") Long orderId);

    /**
     * 根据原订单编号查询售后详情
     */
    @Transactional(readOnly = true)
    PostSaleVO getByorderSn(@Param("orderSn") String orderSn );

    @Transactional(readOnly = true)
    Long getSaleIdByOrderSn(@Param("orderSn") String orderSn);

    /**
     * 根据原订单编号查询售后详情
     */
    @Transactional(readOnly = true)
    PostSaleVO getById(@Param("saleId") Long saleId);

    @Transactional(readOnly = true)
    Integer getConfirm(@Param("saleId") Long saleId);
    /**
     * 根据售后编号查询详情
     */
    @Transactional(readOnly = true)
    List<PostSaleItemVO> getBySaleId(@Param("salesId") Long salesId);

    /**
     * 小程序端-根据售后编号查询详情
     */
    @Transactional(readOnly = true)
    List<PostSaleItemVO> getAppBySaleId(@Param("salesId") Long salesId);

    /**
     * 根据编号查询日志信息
     */
    @Transactional(readOnly = true)
    List<PostSaleLogVO> getLogById(@Param("salesId") Long salesId);


    @Transactional(readOnly = true)
    Page<PostSaleVO> getPage(@Param("page") IPage<PostSaleVO> page, @Param("ew") Wrapper<PostSaleVO> entityWrapper);

    @Transactional(readOnly = true)
    List<PostSaleExcelVO> getExcelPage(@Param("ew") Wrapper<PostSaleVO> entityWrapper);

    @Transactional(readOnly = true)
    List<String> getImg(@Param("salesId") Long salesId,@Param("type") Integer type);

    NotifyBusinessRefundBO getrefund(@Param("orderSn") String orderSn);

    List<PostSaleRelatedVO> getPostChinePrescription(Long recomId);

    List<OrderInfoVO> getOrderInfoById(@Param("recomId") Long recomId,@Param("recomType")  Integer recomType);

    List<OrderInfoVO> getOrderInfoChinese(@Param("recomId") Long recomId);

    List<PostSaleRelatedVO> getPostPrescription(@Param("recomId") Long recomId,@Param("recomType")  Integer recomType);

    void updateReturned(String orderSn);

    void updateDeal(String orderSn);

    List<RecomTransformVO> getMedicationRecom(@Param("orderSn") String orderSn);

    List<RecomTransformVO> getHealthRecom(@Param("orderSn") String orderSn);

    List<RecomTransformVO> getChineseRecom(@Param("orderSn") String orderSn);

    List<PostsaleExcelDTO> findPostsaleExcelDTO(@Param("request") PostsaleListRequest postsaleListRequest);


    List<HealthPrescriptionPostSaleVO> getHealthPrescriptionPostSaleInfo(@Param("ids")List<Long> healthPrescriptionIds);

}
