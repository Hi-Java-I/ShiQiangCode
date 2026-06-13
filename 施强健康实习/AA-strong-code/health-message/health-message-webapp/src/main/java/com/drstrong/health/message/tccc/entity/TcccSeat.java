package com.drstrong.health.message.tccc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 腾讯云呼叫中心客服坐席信息
 * </p>
 *
 * @author lx
 * @since 2023-02-07
 */
@Data
@TableName("tccc_seat")
public class TcccSeat implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 坐席类型：3销售bd、4医生助手
     */
    private Integer seatType;

    /**
     * 坐席用户中心id
     */
    private Long seatUcUserId;

    /**
     * 坐席ErpId
     */
    private String seatErpId;

    /**
     * 坐席姓名
     */
    private String seatName;

    /**
     * 坐席手机号
     */
    private String seatPhone;

    /**
     * 坐席邮箱，此邮箱为注册到tccc的虚拟邮箱，规则a+erpId+@cnstrong.cn
     */
    private String seatEmail;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 删除标记：0未删除，1已删除
     */
    @TableLogic
    private Integer deleteFlag;

    /**
     * 乐观锁
     */
    private Integer version;


}
