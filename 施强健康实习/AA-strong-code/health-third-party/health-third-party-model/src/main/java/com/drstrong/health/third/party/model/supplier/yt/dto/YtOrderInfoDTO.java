package com.drstrong.health.third.party.model.supplier.yt.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description YtOrderInfoDTO
 * @since 2023/9/12
 */
@Data
public class YtOrderInfoDTO implements Serializable {
    private static final long serialVersionUID = 3845625338034966509L;

    /**
     * 处方流水号
     */
    private String sourceSerialNumber;

    /**
     * 物流单号
     */
    private String mailNo;

    /**
     * 物流公司
     */
    private String shipperCode;

    /**
     * 处方状态
     * 0：已取消
     * 1：待处理
     * 2/3：配货中
     * 4：已完成
     */
    private Integer sts;

    /**
     * 物流节点信息
     */
    private String remark;
}
