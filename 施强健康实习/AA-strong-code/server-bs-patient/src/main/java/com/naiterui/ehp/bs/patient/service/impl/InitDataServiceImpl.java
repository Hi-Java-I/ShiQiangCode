package com.naiterui.ehp.bs.patient.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bp.domain.CancelReason;
import com.naiterui.ehp.bs.patient.dao.ICancelReasonDao;
import com.naiterui.ehp.bs.patient.service.IDoctorChargeService;
import com.naiterui.ehp.bs.patient.service.IInitDataService;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.LimitValueConfig;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.vo.common.InitDataVO;
import com.naiterui.ehp.bs.patient.vo.doctor.ServiceVo;

@Service
public class InitDataServiceImpl implements IInitDataService {

    @Autowired
    private ICancelReasonDao cancelReasonDao;
    @Autowired
    private IDoctorChargeService doctorChargeService;

    /**
     * APP启动初始化数据
     * @Author YongYang
     * @Date 2016年7月21日
     * @since 1.0.0
     * @return
     * @see com.naiterui.ehp.bs.patient.service.IInitDataService#getInitData()
     */
    @Override
    public InitDataVO getInitData() {

        InitDataVO initDataVo = new InitDataVO();
        initDataVo.setLimitValue(LimitValueConfig.getLimitConfig());
        String serverTime = ConfigKeyUtil.getString(InitDataVO.SERVER_TIME_NAME);
        String customerServPhone = ConfigKeyUtil.getString(InitDataVO.CUSTOMER_SERV_PHONE_NAME);
        // String cancelDetailStr = ConfigUtil.getString(InitDataVO.CANCEL_DETAIL_LIST_NAME);

        initDataVo.setServerTime(serverTime);
        initDataVo.setCustomerServPhone(customerServPhone);

        List<Map<String, Object>> cancelDetailList = new ArrayList<>();
        List<CancelReason> cancelReasons = this.cancelReasonDao.findCancelReasonList(1);
        /*
        String arr[] = cancelDetailStr.split(",");
        for(String cancelDetail:arr){
            cancelDetailList.add(cancelDetail);
        }
        */
        for (CancelReason cancelReason : cancelReasons) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("code", cancelReason.getCancelCode());
            entry.put("reason", cancelReason.getReason());
            cancelDetailList.add(entry);
        }
        initDataVo.setCancelDetailList(cancelDetailList);
        List<ServiceVo> service = this.doctorChargeService.getAllDoctorCharge();
        initDataVo.setService(service);
        // 默认条件
        Map<String, Object> defaultReq = new HashMap<>();
        defaultReq.put("cityId", PatientConstant.SECOND_CITY_ID);
        defaultReq.put("departId", PatientConstant.SECOND_DEPART_ID);
        initDataVo.setDefaultReq(defaultReq);
        return initDataVo;
    }
}
