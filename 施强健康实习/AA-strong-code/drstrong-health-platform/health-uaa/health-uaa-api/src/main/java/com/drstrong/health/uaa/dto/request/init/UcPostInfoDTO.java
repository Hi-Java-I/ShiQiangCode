package com.drstrong.health.uaa.dto.request.init;

import lombok.Data;

@Data
public class UcPostInfoDTO {
    /**
     * (ERP)岗位ID
     */
    private Integer postId;

    /**
     * 岗位名称
     */
    private String postName;

    /**
     * 公司ID
     */
    private Integer companyId;

    /**
     * 公司名称
     */
    private String companyName;


    private Long ucUserId;
}
