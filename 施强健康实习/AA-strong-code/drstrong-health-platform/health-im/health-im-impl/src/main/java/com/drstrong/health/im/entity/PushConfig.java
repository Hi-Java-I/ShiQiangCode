package com.drstrong.health.im.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("push_config")
public class PushConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("1-患者 2-医生 3-BD 4-健管 参考AccountTypeEnum")
    private Integer accountType;

    @ApiModelProperty("用户中心ID")
    private Long ucUserId;

    @ApiModelProperty("接收新消息通知：0-关闭  1-打开  默认打开")
    private Integer pushSwitch;

    @ApiModelProperty("免打扰模式开关：0-关闭  1-打开  默认关闭")
    private Integer noDisturbingSwitch;

    @ApiModelProperty("免打扰具体值  格式：22:00-7:00")
    private String noDisturbingDetail;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建时间")
    private Date createdAt;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("修改时间")
    private Date changedAt;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("修改人")
    private Long changedBy;

    @TableLogic
    @ApiModelProperty("删除标识")
    private Boolean deleteFlag;


}
