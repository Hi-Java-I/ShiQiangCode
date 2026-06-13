package com.naiterui.ehp.bs.cms.modules.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.postsale.model.dto.PostsaleExcelDTO;
import com.drstrong.health.postsale.model.request.PostsaleListRequest;
import com.naiterui.ehp.bp.bo.payment.NotifyBusinessRefundBO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.mall.entity.PostSale;
import com.naiterui.ehp.bs.cms.modules.mall.vo.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface IPostSaleOrderService extends IService<PostSale> {

    /**
     * 根据订单id展示新增售后订单信息
     * @param orderId
     * @return
     */
    PostSaleVO add(Long orderId);

    PostSaleVO getOrderDetails(String orderSn) throws BusinessException;

    PostSaleVO getPostSaleDetails(Long saleId) throws BusinessException;

    PageVO<PostSaleVO> queryPage(PageParamsVO pageParamsVO, PostSaleVO order);

    String upload(MultipartFile file) throws IOException, BusinessException;

    PostSaleVO processImages(PostSaleVO postSaleVO) throws BusinessException;

    NotifyBusinessRefundBO tiggerReFund(PostSaleVO updateOrder);

    void exportData(PageParamsVO pageParamsVO, PostSaleVO order, HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException;

    List<PostsaleExcelDTO> findOldPostsaleExcelDTO(PostsaleListRequest postsaleListRequest);

    void cancelDeal(String orderSn,Integer recomType);

    List<OrderInfoVO> prescriptList(Long recomId, Integer recomType);

    List<PostSaleRelatedVO> prescripSalesList(Long recomId, Integer recomType);
    List<RecomTransformVO> getcorrespond(String orderSn, Integer recomType);

    PostSaleVO getInfo(String orderSn) throws BusinessException;

    /**
     * 获取健康辅助方售后状态
     *
     * @param healthPrescriptionIds
     * @return {@link Map}<{@link Long}, {@link Integer}>
     */
    Map<Long, Integer> getHealthPrescriptionPostSaleStatusInfo(List<Long> healthPrescriptionIds);
}
