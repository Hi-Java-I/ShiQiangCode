package com.naiterui.ehp.bs.cms.modules.oms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.dto.request.HospitalAppointmentStatisticsRequest;
import com.naiterui.ehp.bs.cms.modules.oms.entity.CureReserveOrder;
import com.naiterui.ehp.bs.cms.modules.oms.feign.ConsultOrderFeignClient;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.CureReserveOrderMapper;
import com.naiterui.ehp.bs.cms.modules.oms.service.ICureReserveOrderService;
import com.naiterui.ehp.bs.cms.modules.oms.vo.CureReserveOrderStatisticsVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.CureReserveOrderVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * @author xialiang
 * @Description
 * @date Created in 19:47 2021/9/15
 */
@Service
public class CureReserveOrderServiceImpl extends ServiceImpl<CureReserveOrderMapper, CureReserveOrder> implements ICureReserveOrderService {
    @Resource
    private ConsultOrderFeignClient consultOrderFeignClient;


    @Override
    public PageVO<CureReserveOrder> queryPage(NewPageParamsVO pageParamsVO, CureReserveOrderVO cureReserveOrderVO) {
        QueryWrapper<CureReserveOrder> entityWrapper = buildEntityWrapper(cureReserveOrderVO);

        IPage<CureReserveOrder> page = this.baseMapper.selectPage(pageParamsVO.getPage(), entityWrapper);
        return PageVO.toPageVo(page);
    }

    @Override
    public CureReserveOrder detail(Long id) {
        return this.baseMapper.selectById(id);
    }

    @Override
    public List<CureReserveOrderStatisticsVO> queryAppointRegisterstatistics(HospitalAppointmentStatisticsRequest request) {
        CommonResponse<List<CureReserveOrderStatisticsVO>> response = consultOrderFeignClient.queryAppointRegisterstatistics(request);
        if (response != null && response.getCode() == 0) {
            return response.getData();
        }
        throw new BusinessException(response.getMsg());
    }

    private QueryWrapper<CureReserveOrder> buildEntityWrapper(CureReserveOrderVO orderVO) {
        QueryWrapper<CureReserveOrder> entityWrapper = new QueryWrapper<>();
        String reserveSn = orderVO.getReserveSn();
        entityWrapper.eq(StringUtils.isNotBlank(reserveSn), "reserve_sn", reserveSn);
        Long ucPatientId = orderVO.getUcPatientId();
        entityWrapper.like(ObjectUtils.isNotNull(ucPatientId), "uc_patient_id", ucPatientId);
        Long ucDoctorId = orderVO.getUcDoctorId();
        entityWrapper.like(ObjectUtils.isNotNull(ucDoctorId), "uc_doctor_id", ucDoctorId);
        String patientName = orderVO.getPatientName();
        entityWrapper.like(StringUtils.isNotBlank(patientName), "patient_name", patientName);
        String doctorName = orderVO.getDoctorName();
        entityWrapper.like(StringUtils.isNotBlank(doctorName), "doctor_name", doctorName);
        Integer reserveType = orderVO.getReserveType();
        entityWrapper.eq(ObjectUtils.isNotEmpty(reserveType), "reserve_type", reserveType);
        Integer reserveState = orderVO.getReserveState();
        entityWrapper.eq(ObjectUtils.isNotEmpty(reserveState),"reserve_state",reserveState);
        Date reserveDateFrom = orderVO.getReserveDate();
        if (reserveDateFrom != null){
            entityWrapper.between("reserve_date", reserveDateFrom, getDay(reserveDateFrom, 1));
        }
        Date createdAtFrom = orderVO.getCreatedAtFrom();
        entityWrapper.ge(ObjectUtils.isNotEmpty(createdAtFrom), "created_at", createdAtFrom);
        Date createdAtTo = orderVO.getCreatedAtTo();
        if (createdAtTo != null){
            entityWrapper.le(ObjectUtils.isNotEmpty(createdAtTo ), "created_at", getDay(createdAtTo, 1));
        }
        entityWrapper.orderBy( true,false,"id" );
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
