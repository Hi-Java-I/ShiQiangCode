/**
 * 
 */
package com.naiterui.ehp.bs.doctor.prodocl;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description PUSH数据
 */
public class PushTask implements Serializable {

    /**
     * <简短描述>
     */
    private static final long serialVersionUID = 3391063787629190922L;

    private String id;
    /** 医生d */
    private String userType;
    /** 用户ID */
    private Long userId;
    /** 用户名 */
    private String name;
    /** 消息参数 */
    private String messageParams;
    /** 任务ID */
    private String taskId;
    /** 创建时间 */
    private Date createdAt;

    /**
     * 创建PushTask实例
     * @throws 异常信息
     */
    public PushTask() {
        super();
    }

    /**
     * 创建PushTask实例
     * @param userType
     * @param userId
     * @param messageParams
     * @param taskId
     * @param createdAt
     * @throws 异常信息
     */
    public PushTask(String userType, Long userId, String name, String messageParams, String taskId) {
        super();
        this.userType = userType;
        this.name = name;
        this.userId = userId;
        this.messageParams = messageParams;
        this.taskId = taskId;
        this.createdAt = new Date();
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserType() {
        return this.userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public Long getUserId() {
        return this.userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMessageParams() {
        return this.messageParams;
    }

    public void setMessageParams(String messageParams) {
        this.messageParams = messageParams;
    }

    public String getTaskId() {
        return this.taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public Date getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
