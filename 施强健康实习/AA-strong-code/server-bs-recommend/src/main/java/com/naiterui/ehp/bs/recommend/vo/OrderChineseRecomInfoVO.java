package com.naiterui.ehp.bs.recommend.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 中药订单的基础信息
 *
 * @author liuqiuyi
 * @date 2022/6/17 14:21
 */
@Data
public class OrderChineseRecomInfoVO implements Serializable {
    private static final long serialVersionUID = 1146693220423012842L;

    /**
     * 订单完成时间
     */
    private Date completedTime;

    /**
     * 贴数
     */
    private Integer postsNum;
}
