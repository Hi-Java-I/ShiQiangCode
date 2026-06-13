package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;


/**
 * @author zhangzhenwu
 */
@Data
public class ReadMsgMemberVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("1 医生，0患者，6销售，7 医助")
    private Integer identityType;

    @ApiModelProperty("用户中心ID")
    private Long ucUserId;

    @ApiModelProperty("环信ID")
    private String emUserId;

    @ApiModelProperty("用户姓名")
    private String userName;

    @ApiModelProperty("已读时间")
    private Date readTime;

    @ApiModelProperty("头像地址")
    private String headUrl;

}
