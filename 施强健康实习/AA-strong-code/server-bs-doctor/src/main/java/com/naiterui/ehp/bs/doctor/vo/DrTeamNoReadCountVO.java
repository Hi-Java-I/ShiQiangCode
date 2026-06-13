package com.naiterui.ehp.bs.doctor.vo;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DrTeamNoReadCountVO {


    @ApiModelProperty(value = "加入团队Id")
    private  String  joinGroupId;

    @ApiModelProperty(value = "自己团队Id")
    private  String  ownGroupId;


    @ApiModelProperty(value = "未读消息数量")
    private  Long noReadCount;

}
