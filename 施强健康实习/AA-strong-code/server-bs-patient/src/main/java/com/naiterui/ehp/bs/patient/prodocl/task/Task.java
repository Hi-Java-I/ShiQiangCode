package com.naiterui.ehp.bs.patient.prodocl.task;

import java.io.Serializable;
import java.util.Map;

public class Task implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 5645770729783263717L;

    private String hosts;

    private String invokeTime;
    private Integer taskType;
    private String unionId;
    private String callBack;
    private Map<String, String> paramMap;

    public String getHosts() {
        return this.hosts;
    }

    public String getInvokeTime() {
        return this.invokeTime;
    }

    public void setInvokeTime(String invokeTime) {
        this.invokeTime = invokeTime;
    }

    public Integer getTaskType() {
        return this.taskType;
    }

    public void setTaskType(Integer taskType) {
        this.taskType = taskType;
    }

    public String getUnionId() {
        return this.unionId;
    }

    public void setUnionId(String unionId) {
        this.unionId = unionId;
    }

    public String getCallBack() {
        return this.callBack;
    }

    public void setCallBack(String callBack) {
        this.callBack = callBack;
    }

    public Map<String, String> getParamMap() {
        return this.paramMap;
    }

    public void setParamMap(Map<String, String> paramMap) {
        this.paramMap = paramMap;
    }

    public void setHosts(String hosts) {
        this.hosts = hosts;
    }

    @Override
    public String toString() {
        return "Task{" + "hosts='" + this.hosts + '\'' + ", invokeTime='" + this.invokeTime + '\'' + ", taskType=" + this.taskType + ", unionId='"
                + this.unionId + '\'' + ", callBack='" + this.callBack + '\'' + ", paramMap=" + this.paramMap + '}';
    }
}
