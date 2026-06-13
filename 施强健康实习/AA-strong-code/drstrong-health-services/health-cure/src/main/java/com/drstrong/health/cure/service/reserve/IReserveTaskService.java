package com.drstrong.health.cure.service.reserve;


import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/8/30 16:49
 */
public interface IReserveTaskService {

    void remind(Integer remindDateDiff, String reserveState, Boolean byPassCache);

    String statisticsTomorrow(String date);

    void notConfirmReserveDeal(String startDateStr, String endDateStr);

    void sendOfficialAccountMessage(String dateStr, Long ucPatientId);

    void syncCureOrderStatus(Long reserveId);
}
