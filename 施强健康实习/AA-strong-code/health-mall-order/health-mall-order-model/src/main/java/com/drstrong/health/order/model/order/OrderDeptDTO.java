package com.drstrong.health.order.model.order;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName: OrderDeptDTO
 * @Author:fant
 * @Description: 订单部门维表传递对象
 * @Date:Create in 19:38 2022/8/24
 * @version: v2.0
 */
@Data
public class OrderDeptDTO implements Serializable {
    private static final long serialVersionUID = -2365636679275127184L;
    /**
     * 订单编号
     */
    private String orderSn;
    /**
     * 医药代表id
     */
    private Long businessId;
    /**
     * 代表名称
     */
    private String businessName;
    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * 医生名称
     */
    private String doctorName;
    /**
     * 公司部门id
     */
    private Long deptId;
    /**
     * 部门名称
     */
    private String deptName;
    /**
     * 创建(提交)时间
     */
    private Date createdAt;
    /**
     * 创建人
     */
    private String createdBy;
    /**
     * 部门领导ID
     */
    private Long leaderId;
    /**
     * 部门领导名称
     */
    private String leaderName;
    /**
     * 修改时间
     */
    private Date changedAt;
    /**
     * 修改人
     */
    private String changedBy;
    /**
     * 版本号
     */
    private Integer version;
    /**
     * BD部门 0：是，1：否
     */
    private Integer bdDepart;
    /**
     * 岗位类型 0：主岗，1：副岗
     */
    private Integer jobType;
    /**
     * 是否删除：0：正常 1：删除
     */
    private Boolean delFlag;
    /**
     * 订单ID
     */
    private Long orderId;
    /**
     * 架构层级
     */
    private String content;

    private Integer doctorType;
}
