package com.naiterui.ehp.bs.cms.modules.supervision.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/6/14
 * @Description:
 */
@Data
public class OrganProtocolReq extends BaseVO {
    private static final long serialVersionUID = -107270504092539972L;
    @NotNull
    private String protocolType;
    private String status;
    private String protocolContent;
    @NotNull
    private Date releaseDate;
    @NotNull
    private Date updateTime = new Date();
    @NotNull
    private String fileId;
    @NotNull
    private String action;
}