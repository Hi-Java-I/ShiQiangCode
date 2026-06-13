package com.drstrong.health.order.service;

import com.drstrong.health.order.model.bo.LogisticsZbCallBackBO;
import com.drstrong.health.order.model.vo.LogisticOperateLogResponse;
import com.drstrong.health.ware.model.result.ResultVO;

import java.util.List;

public interface LogisticCompanyService {

    ResultVO<Void> updateLogistics(String orderSn, Long userId, String userName);

    List<LogisticOperateLogResponse> getLogs(String orderSn);

    void callBack(LogisticsZbCallBackBO logisticsZbCallBackBO);

    void gspCallBack(LogisticsZbCallBackBO logisticsZbCallBackBO);
}
