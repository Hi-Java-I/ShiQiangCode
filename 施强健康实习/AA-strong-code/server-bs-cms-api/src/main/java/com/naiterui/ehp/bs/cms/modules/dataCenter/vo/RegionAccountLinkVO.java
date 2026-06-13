package com.naiterui.ehp.bs.cms.modules.dataCenter.vo;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

/**
 * @Auther: lw
 * @Date: 2020/5/23
 * @Description:
 */
@Data
@ToString
public class RegionAccountLinkVO implements Serializable{

    private static final long serialVersionUID = 1981706227280313175L;
    
    /**
     * 账号userId
     */
    private Long userId;
    /**
     * 对应的部门id
     */
    private Long deptId;
}