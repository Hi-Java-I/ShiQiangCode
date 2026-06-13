package com.naiterui.ehp.bs.cms.modules.oms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.entity.CureServicePackOrder;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.CureServicePackOrderMapper;
import com.naiterui.ehp.bs.cms.modules.oms.service.ICureServicePackOrderService;
import com.naiterui.ehp.bs.cms.modules.oms.vo.CureServicePackOrderVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;

/**
 * @author xialiang
 * @Description
 * @date Created in 21:05 2021/9/15
 */
@Service
public class CureServicePackOrderServiceImpl extends ServiceImpl<CureServicePackOrderMapper, CureServicePackOrder> implements ICureServicePackOrderService {
    @Override
    public PageVO<CureServicePackOrderVO> queryPage(NewPageParamsVO pageParamsVO, CureServicePackOrderVO cureServicePackOrderVO) {
        QueryWrapper<CureServicePackOrderVO> entityWrapper = buildEntityWrapper(cureServicePackOrderVO);
        IPage<CureServicePackOrderVO> page = this.baseMapper.getPage(pageParamsVO.getPage(), entityWrapper);
        return PageVO.toPageVo(page);
    }


    private QueryWrapper<CureServicePackOrderVO> buildEntityWrapper(CureServicePackOrderVO orderVO) {
        QueryWrapper<CureServicePackOrderVO> entityWrapper = new QueryWrapper<>();
        String orderSn = orderVO.getOrderSn();
        entityWrapper.eq(StringUtils.isNotBlank(orderSn), "aa.order_sn", orderSn);
        Long ucPatientId = orderVO.getUcPatientId();
        entityWrapper.like(ObjectUtils.isNotNull(ucPatientId), "aa.uc_patient_id", ucPatientId);
        Long ucDoctorId = orderVO.getUcDoctorId();
        entityWrapper.like(ObjectUtils.isNotNull(ucDoctorId), "aa.uc_doctor_id", ucDoctorId);
        String wxOrderSn = orderVO.getWxOrderSn();
        entityWrapper.like(ObjectUtils.isNotNull(wxOrderSn), "aa.wx_order_sn", wxOrderSn);
        Integer orderStatus = orderVO.getOrderStatus();
        entityWrapper.eq(ObjectUtils.isNotNull(orderStatus), "aa.order_status", orderStatus);

        String patientName = orderVO.getPatientName();
        entityWrapper.like(StringUtils.isNotBlank(patientName), "aa.patient_name", patientName);
        String doctorName = orderVO.getDoctorName();
        entityWrapper.like(StringUtils.isNotBlank(doctorName), "aa.doctor_name", doctorName);

        Integer currentStatus = orderVO.getCurrentStatus();
        if (currentStatus != null && currentStatus== 0){
            entityWrapper.ge("aa.expired_date", new Date(System.currentTimeMillis()));
        }else if (currentStatus != null && currentStatus == 1){
            entityWrapper.le("aa.expired_date",  new Date(System.currentTimeMillis()));
        }
        Date createdAtFrom = orderVO.getCreatedAtFrom();
        entityWrapper.ge(ObjectUtils.isNotEmpty(createdAtFrom), "aa.created_at", createdAtFrom);
        Date createdAtTo = orderVO.getCreatedAtTo();
        if (createdAtTo != null){
            entityWrapper.le(ObjectUtils.isNotEmpty(createdAtTo ), "aa.created_at", getDay(createdAtTo, 1));
        }
        Date payFrom = orderVO.getPayTimeFrom();
        entityWrapper.ge(ObjectUtils.isNotEmpty(payFrom), "aa.pay_time", payFrom);
        Date payTo = orderVO.getPayTimeTo();
        if (payTo != null){
            entityWrapper.le(ObjectUtils.isNotEmpty(payTo), "aa.pay_time", getDay(payTo, 1));
        }
        entityWrapper.orderBy(true,false,"aa.id");
        if (entityWrapper.isEmptyOfEntity()){
            entityWrapper.ge("id", "0");
        }
        return entityWrapper;
    }

    public static Date getDay(Date date, Integer days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        date = calendar.getTime();
        return date;
    }

}
