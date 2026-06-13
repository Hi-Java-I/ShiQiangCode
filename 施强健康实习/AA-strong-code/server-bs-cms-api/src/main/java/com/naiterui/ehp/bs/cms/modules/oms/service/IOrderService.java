package com.naiterui.ehp.bs.cms.modules.oms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.entity.Order;
import com.naiterui.ehp.bs.cms.modules.oms.vo.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public interface IOrderService extends IService<Order> {

    PageVO<OrderVO> queryPage(PageParamsVO pageParamsVO, OrderVO order) throws BusinessException;
    PageVO<OrderVO2> queryPage2(PageParamsVO pageParamsVO, OrderVO order) throws BusinessException;
    PageVO<OrderVO> queryCommodityPage(PageParamsVO pageParamsVO, OrderVO orderVO);
    PageVO<OrderVO2> queryCommodityPage2(PageParamsVO pageParamsVO, OrderVO orderVO);
    List<StatisticalVO> getStatisticalVO(PageParamsVO pageParamsVO, OrderVO order);

    OrderVO getOrderDetails(Long orderId);
    OrderVO getCommodityDetails(Long orderId);
    List<OrderVO> getByPatientId(Long pateintId);

    /**
     * 导出订单
     * @param pageParamsVO
     * @param order
     * @param request
     * @param response
     * @return
     */
    void exportOrderData(PageParamsVO pageParamsVO,OrderVO order, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException;

    void exportCommodityData(PageParamsVO pageParamsVO,OrderVO order, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException;

    /**
     * 获取所有的内部药房和三方药店
     * @return
     */
    List<WarehouseAndPharmacyVO> getWarehouseAndPharmacy();

    List<ChineseMedicineDeliveryVO> importChineseMedicineDelivery(MultipartFile file) throws BusinessException;

    PageVO<OrderVO2> queryMedicinePage(Long recomId) throws BusinessException;

    /**
     * 根据处方 id 查询商城的订单信息
     *
     * @param recomId 处方 id
     * @return 订单信息
     * @author liuqiuyi
     * @date 2022/9/3 16:42
     */
	List<OrderVO2> queryMallOrderByRecomId(Long recomId);
}
