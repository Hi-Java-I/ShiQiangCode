package com.drstrong.health.cure.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author xialiang
 * @Description
 * @date Created in 15:40 2021/10/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderPayInfoDTO {
    private Long payByUserId;
    private Date payTime;
    //暂时写死 后续再从数据库取
    private String payWay = "微信支付";
}
