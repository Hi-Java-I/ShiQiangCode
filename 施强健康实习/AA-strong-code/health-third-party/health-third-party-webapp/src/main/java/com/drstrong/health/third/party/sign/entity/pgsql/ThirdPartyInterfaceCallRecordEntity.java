package com.drstrong.health.third.party.sign.entity.pgsql;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@TableName("third_party_interface_call_record")
public class ThirdPartyInterfaceCallRecordEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "第三方公钥")
    private String thirdPartyApiKey;

    @ApiModelProperty(value = "请求路径")
    private String requestPath;

    @ApiModelProperty(value = "http请求类型")
    private String httpType;

    @ApiModelProperty(value = "请求头")
    private String requestHeaders;

    @ApiModelProperty(value = "请求参数")
    private String requestParam;

    @ApiModelProperty(value = "响应数据")
    private String responseParam;

    @ApiModelProperty(value = "请求状态")
    private String requestState;

    @ApiModelProperty(value = "异常数据")
    private String exceptionDesc;

    @ApiModelProperty(value = "备注")
    private String remarks;

    @ApiModelProperty(value = "创建人")
    private Long createdBy;

    @ApiModelProperty(value = "修改人")
    private Long changedBy;

    @ApiModelProperty(value = "删除标记 0未删除 1已删除")
    private Integer delFlag;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "修改时间")
    private Date changedAt;

}
