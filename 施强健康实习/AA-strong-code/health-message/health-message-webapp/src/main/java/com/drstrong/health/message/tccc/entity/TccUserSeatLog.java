package com.drstrong.health.message.tccc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 注册坐席记录日志表
 * @author chengliangliang
 * @TableName tcc_user_seat_log
 */
@TableName(value ="tcc_user_seat_log")
@Data
public class TccUserSeatLog implements Serializable {
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * erp对应的档案号
     */
    private String seatErpId;

    /**
     * 用户id
     */
    private Long ucUserId;

    /**
     * 用户手机号
     */
    private String mobile;

    /**
     * 用户名称
     */
    private String userName;

    /**
     * 用户类型 3:BD 4:医助
     */
    private Integer seatType;

    /**
     * 操作类型 1:注册坐席 2:删除坐席 3:更换绑定手机号
     */
    private Integer operateType;

    /**
     * 坐席邮箱，此邮箱为注册到tccc的虚拟邮箱，规则a+erpId+@cnstrong.cn
     */
    private String seatEmail;

    /**
     * 是否成功
     */
    private Integer isSuccess;

    /**
     * 响应消息
     */
    private String resMessage;

    /**
     * 创建人 id
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改人 id
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 是否删除 0:未删除 1:已删除
     */
    private Integer isDeleted;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}