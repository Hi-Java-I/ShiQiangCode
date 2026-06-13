package com.drstrong.health.im.domain.mongo;

import com.drstrong.health.imapi.domain.dto.SessionSnapshotInfo;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @description: 环信群聊基本信息
 * @author: xushaohua
 * @date: 2021-8-19
 */
@Document(collection = "im_session_snapshot")
@Data
@Accessors(chain = true)
public class SessionSnapshot implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * mongoId
     */
    @Field("_id")
    private String id;

    /**
     *  1 医生，0患者，6医助
     */
    private Integer identityType;

    /**
     *  用户中心id
     */
    private Long ucUserId;

    /**
     *  最新记录的更新时间 或插入时间
     */
    private Date time;

    /**
     * session具体信息列表
     */
    private List<SessionSnapshotInfo> sessionSnapshotInfoList;
}
