package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.cure.bo.old.UnifiedOrderResultBO;
import com.drstrong.health.cure.dto.ConsultOrderQueryDTO;
import com.drstrong.health.cure.dto.ConsultPayInfoDTO;
import com.drstrong.health.cure.dto.CureConsultOrderDTO;
import com.drstrong.health.cure.entity.CureConsultOrder;
import com.drstrong.health.cure.vo.consult.ConsultOrderListVO;
import com.drstrong.health.cure.vo.consult.ConsultOrderShareVO;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 问诊订单 服务类
 * </p>
 *
 * @author lixing
 * @since 2021-09-05
 */
public interface ICureConsultOrderService extends IService<CureConsultOrder> {

    /**
     * 生成问诊订单，同时支付
     *
     * @param cureConsultOrderDTO
     * @param request
     * @return
     */
    CommonResponse<UnifiedOrderResultBO> createConsultOrderAndPay(CureConsultOrderDTO cureConsultOrderDTO, HttpServletRequest request);

    /**
     * 问诊订单列表
     *
     * @param current 当前页
     * @param size 每页显示条数
     * @param queryDTO
     * @return
     */
    PageResult<ConsultOrderListVO> listConsultOrder(Integer current, Integer size, ConsultOrderQueryDTO queryDTO);

    /**
     * 生成问诊订单并分享
     * @param cureConsultOrderDTO
     * @return
     */
    CommonResponse<ConsultOrderShareVO> createConsultOrderAndShare(CureConsultOrderDTO cureConsultOrderDTO);

    /**
     * 在分享的问诊订单处支付
     * @param cureConsultOrderDTO
     * @param request
     * @return
     */
    CommonResponse<Object> pay(CureConsultOrderDTO cureConsultOrderDTO, HttpServletRequest request);

    /**
     * 获取问诊的支付信息map
     *
     * @param consultIds
     * @return {@link Map< Long, ConsultPayInfoDTO>}
     * @author lx
     * @date 2022/4/26 19:38
     */
    Map<Long, ConsultPayInfoDTO> getConsultPayInfoMap(List<Long> consultIds);

    @Deprecated
    CureConsultOrder selectByConsultId(Long consultId);

    List<CureConsultOrder> selectByCreateTimeAndType(Date startTime, Date endTime, Integer orderType);

    /**
     * 根据咨询id查询问诊订单
     *
     * @author liuqiuyi
     * @date 2025/11/3 19:13
     */
    List<CureConsultOrder> queryByConsultIdAndOrderTypeAndPayStatus(Long consultId, Integer orderType, Integer payStatus);
}
