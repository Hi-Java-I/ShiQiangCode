package com.naiterui.ehp.bs.cms.modules.wms.vo;

import lombok.Data;

/**
 * @author lx
 * @date 2022/8/10 11:13
 */
@Data
public class DoctorAssistantServiceStatisticsVO {
    /**
     * 月服务次数
     */
    private Integer monthServiceCnt;
    /**
     * 年服务次数
     */
    private Integer yearServiceCnt;

    /**
     * 月服务人次
     */
    private Integer monthServicePeopleCnt;
    /**
     * 年服务人次
     */
    private Integer yearServicePeopleCnt;
}
