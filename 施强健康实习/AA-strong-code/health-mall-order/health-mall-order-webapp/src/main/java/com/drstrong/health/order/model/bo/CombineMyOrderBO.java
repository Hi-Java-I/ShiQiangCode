package com.drstrong.health.order.model.bo;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/10 17:27
 */
@Data
public class CombineMyOrderBO extends PageBO implements Serializable {
    private static final long serialVersionUID = -7220989897317566608L;
    private Integer orderStatus;

    private Integer orderType;

    private Long userId;

    private Boolean patientDelFlag = false;
}
