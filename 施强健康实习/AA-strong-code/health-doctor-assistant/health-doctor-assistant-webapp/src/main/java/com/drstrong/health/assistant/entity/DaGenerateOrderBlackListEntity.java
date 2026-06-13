package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 医生助手生成工单白名单表
 *
 * @author liping
 * @since 2021-12-27
 */
@Data
@TableName("da_generate_order_black_list")
public class DaGenerateOrderBlackListEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生姓名
     */
    private String doctorName;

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
     * 工单类型 1:医助医生 2:测试医助医生  6:bd
     */
    private Integer workOrderType;

    @TableLogic
    private Integer deleteFlag;


    /**
     * 名单类型 1 销售 黑名单  2健管黑名单
     */
    private Integer listType;

}
