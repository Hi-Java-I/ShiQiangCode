package com.naiterui.ehp.bs.cms.modules.user.vo;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bs.cms.common.json.Dict;
import com.naiterui.ehp.bs.cms.common.json.Fen2Yuan;

import lombok.Data;

@Data
public class ConsultSessionVO {
    private Long id;
    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    private Long doctorId;

    private String doctorName;

    private Long patientId;

    private String patientName;

    /**
     * 会话关系。0：患者发起；1：医生发起
     */
    @Dict(type = "consult_session_relation")
    private Integer relation;

    @Fen2Yuan
    private Integer cost;

    /**
     * 会话ID
     */
    private String sessionId;

}
