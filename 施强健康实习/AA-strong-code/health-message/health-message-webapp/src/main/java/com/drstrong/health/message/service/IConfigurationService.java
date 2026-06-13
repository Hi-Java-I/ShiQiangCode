package com.drstrong.health.message.service;

import com.drstrong.health.message.model.response.dto.AnalyzeDTO;

/**
 * @Author Zan
 * @Create 2025/12/15 11:32
 * @ClassName: IConfigurationService
 * @Description : 配置Service
 */
public interface IConfigurationService {

    AnalyzeDTO analyzeConsultReservationKey(Object consultReservationKey);

}
