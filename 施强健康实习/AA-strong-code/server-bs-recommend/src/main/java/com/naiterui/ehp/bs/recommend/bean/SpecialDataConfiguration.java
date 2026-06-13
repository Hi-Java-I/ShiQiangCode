package com.naiterui.ehp.bs.recommend.bean;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
* 特殊数据配置表
*
* @author zzw
* @date 2021-11-01 10:09:26
*/
@Data
@TableName("special_data_configuration")
public class SpecialDataConfiguration {
    /**
    * 主键
    */
    @ApiModelProperty(value = "主键" ,required = true)
    @TableId
    private Long id;

    /**
    * 新增药品
    */
    @ApiModelProperty(value = "业务ID/CODE",required = true)
    private String businessId;

    /**
    * 删除药品
    */
    @ApiModelProperty(value = "业务场景",required = true)
    private String businessScene;

    /**
     * 创建时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changedAt;

    /**
     * 更新人
     */
    private Long changedBy;

    /**
     * 删除标记  1：已删除  0 ：正常未删除
     */
    @TableLogic
    private Boolean deleteFlag;
}