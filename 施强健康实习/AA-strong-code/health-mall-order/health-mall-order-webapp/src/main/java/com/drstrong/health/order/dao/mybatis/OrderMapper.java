package com.drstrong.health.order.dao.mybatis;

import cn.strong.common.base.Page;
import cn.strong.mybatis.plus.extend.CustomBaseMapper;
import com.drstrong.health.common.dto.prescription.MedicationDealDTO;
import com.drstrong.health.order.dao.mysql.query.OrderQuery;
import com.drstrong.health.order.model.dto.AgreementSaleDTO;
import com.drstrong.health.order.model.dto.OrderDTO;
import com.drstrong.health.order.model.dto.OrderDeliveryDTO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.request.OrderInvoiceSearchRequest;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.order.model.vo.CmsOrderInvoiceBaseInfoVO;
import com.drstrong.health.order.model.vo.MyOrderVO;
import com.drstrong.health.order.model.vo.RecomMaxEndTimeVO;
import com.drstrong.health.order.model.vo.RecomMaxPayTimeVO;
import com.drstrong.health.payment.mq.model.PayNotifyBusinessMsg;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 订单主表 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
public interface OrderMapper extends CustomBaseMapper<OrderDO> {

    List<OrderDO> findParentOrderByPage(@Param("orderQuery") OrderQuery orderQuery ,@Param("page") Page<?> page);

    List<OrderDO> findSubOrderByPage(@Param("orderStatus")Integer orderStatus,@Param("userId")Long userId,@Param("page") Page<MyOrderVO> page);

    List<OrderDO> selectSubOrderByPage(@Param("orderQuery")OrderQuery orderQuery, @Param("page") com.baomidou.mybatisplus.extension.plugins.pagination.Page<?> page);

    OrderDTO findOrderDTOByOrderSn(@Param("orderSn") String orderSn);
    /**
     * 根据店铺id查询符合要求的订单  订单状态为25、27 供应商id为1  退货状态为1
     * @param storeId 店铺id
     * @return 查询所得
     */
    List<OrderDO> selectByStoreId(Long storeId);

    List<RecomMaxEndTimeVO> getDueAtUcPatientIdListByDoctorId(@Param("doctorId") Long doctorId);

    List<RecomMaxEndTimeVO> batchGetDueAtUcPatientIdListByDoctorIds(@Param("doctorIds") Set<Long> doctorIds);

    List<RecomMaxPayTimeVO> batchGetRecomOrderMaxPayTime(@Param("doctorIds")Set<Long> doctorIds,
                                                         @Param("beginDate")String beginDate,
                                                         @Param("endDate")String endDate);


    com.baomidou.mybatisplus.extension.plugins.pagination.Page<CmsOrderInvoiceBaseInfoVO> pageCmsSearchOrderInvoiceInfo(com.baomidou.mybatisplus.extension.plugins.pagination.Page<CmsOrderInvoiceBaseInfoVO> entityPage, @Param("request") OrderInvoiceSearchRequest request);


    List<CmsOrderInvoiceBaseInfoVO> listCmsSearchOrderInvoiceInfo(@Param("request") OrderInvoiceSearchRequest request);

    List<OrderDeliveryDTO>  selectOrderDeliveryDTOList(@Param("dateFrom") String dateFrom, @Param("dateTo") String dateTo);

    List<MedicationDealDTO> getInitMedicationChineseOrderListByDate(@Param("startDate") String startDate, @Param("endDate") String endDate);

    List<OrderDO> queryDepositOrderInfoByStatues(@Param("orderStatus") Set<Integer> orderStatus, @Param("orderTypes") Set<Integer> orderTypes, @Param("createAtStart") LocalDateTime createAtStart);

    List<MedicationDealDTO> getInitMedicationWesternOrderListByDate(@Param("startDate") String dateFrom, @Param("endDate") String dateTo);

    List<PatientOrderVO> getOrderInfoByPatientIdAndOrderTime(@Param("ucPatientIdList") List<Long> ucPatientIdList, @Param("orderType") Integer orderType, @Param("startDate") Date startDate, @Param("endDate") Date endDate);

    Date getNewestOrderTimeByUserId(@Param("ucPatientId") Long ucPatientId, @Param("doctorId") Long doctorId, @Param("orderType") Integer orderType);

    List<PatientOrderVO> getOrderInfoByOrderTime(@Param("startDate") Date startDate, @Param("endDate") Date endDate);


    List<String> getOrderSnListByDoctorId(@Param("doctorId") Long doctorId);


    void updateOrderStatusBySn(@Param("orderSn") String orderSn, @Param("orderStatus") Integer orderStatus, @Param("orderSubStatus") Integer orderSubStatus, @Param("payMessage") PayNotifyBusinessMsg payMessage);

    List<OrderDO> getMissingOrderDeptData(@Param("startDate") String startDate, @Param("endDate") String endDate, @Param("orderTypeList") Set<Integer> orderTypeList, @Param("doctorType") Integer doctorType);

    List<AgreementSaleDTO> getAgreementSale(@Param("prescriptionSnList") List<String> prescriptionSnList, @Param("orderStatus") Integer orderStatus, @Param("startDate") Date startDate);

    List<OrderDO> orderStatusExceptionCheck(@Param("orderSubStatusList") List<Integer> orderSubStatusList);

    OrderDO selectOrdersByDoctorIdAndPatientId(Long doctorId, Long ucPatientId);
}
