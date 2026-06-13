package com.drstrong.health.assistant.service;

import com.drstrong.health.assistant.entity.DataComplete;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.model.dto.DataCompleteDTO;
import com.drstrong.health.assistant.model.request.DataAnalyseRequest;
import com.drstrong.health.assistant.model.response.DataAnalyseDataCompeteResp;

/**
 * <p>
 * 医生助手数据完善统计表 服务类
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-02-06
 */
public interface IDataCompleteService extends IService<DataComplete> {

    void updateOrSaveDataComplete(DataCompleteDTO dataCompleteDTO);


    /**
     * 数据中心列表 - 数据完善度
     */
    DataAnalyseDataCompeteResp listDataComplete(DataAnalyseRequest request);
}
