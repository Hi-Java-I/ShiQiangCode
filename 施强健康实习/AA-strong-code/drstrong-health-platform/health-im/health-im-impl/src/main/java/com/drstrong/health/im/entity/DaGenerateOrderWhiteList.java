package com.drstrong.health.im.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
* 医生助手生成工单白名单表
*
* @author zzw
* @date 2022-05-11 14:34:20
*/
@Data
@TableName("da_generate_order_white_list")
public class DaGenerateOrderWhiteList {

    /**
    * 主键id
    */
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
    * 工单类型 1:医助医生 2:测试医助医生
    */
    private Integer workOrderType;

}