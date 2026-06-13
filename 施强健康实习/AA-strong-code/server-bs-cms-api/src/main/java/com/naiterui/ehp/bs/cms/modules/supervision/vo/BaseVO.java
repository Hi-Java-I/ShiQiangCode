package com.naiterui.ehp.bs.cms.modules.supervision.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @Auther: lw
 * @Date: 2020/6/13
 * @Description:
 */
@Data
public class BaseVO implements Serializable{
    private static final long serialVersionUID = 8973498493939049524L;
         
    //机构唯一号
    private String organID = "MA2GP5HG433012215A1002 ";
    //监管平台机构ID
    private String unitID = "477C97B9-597F-4425-B2A2-E08579592C81";
    //机构名称
    private String organName = "桐庐施强医院";
}