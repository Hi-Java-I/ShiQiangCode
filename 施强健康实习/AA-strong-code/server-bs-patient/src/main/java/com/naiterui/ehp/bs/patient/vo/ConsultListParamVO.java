/**
 * 
 */
package com.naiterui.ehp.bs.patient.vo;

/**
 * 患者咨询记录参数VO
 * @author Gaoll
 * @since HZD-1.0.0
 */
public class ConsultListParamVO {

    /**
     * 会话Id
     */
    private String sessionId;

    /**
     * 发送 者ID
     */
    private Long doctorId;

    /**
     * 接受者ID
     */
    private Long patientId;

    /**
     * 页码
     */
    private Integer pageNo;

    /**
     * 每页条数
     */
    private Integer pageSize;

    /**
     * 0:升序,1:倒序
     */
    private Integer orderBy;

    /**
     * 0:已结束会话;1:未完成的会话;2全部的会话
     */
    private Integer status;

    /**
     * 是否免单
     * 0:免费;1:收费;
     */
    private Integer freeFlag;

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Integer getPageNo() {
        return pageNo;
    }

    public void setPageNo(Integer pageNo) {
        this.pageNo = pageNo;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public Integer getFreeFlag() {
        return freeFlag;
    }

    public void setFreeFlag(Integer freeFlag) {
        this.freeFlag = freeFlag;
    }

    public Integer getOrderBy() {
        return orderBy;
    }

    public void setOrderBy(Integer orderBy) {
        this.orderBy = orderBy;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    /**
     * @Author Gaoll
     * @Date 2016年8月12日
     * @since 1.0.0
     * @return
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        return "ConsultListParamVO [sessionId=" + this.sessionId + ", doctorId=" + this.doctorId + ", patientId=" + this.patientId + ", pageNo="
                + this.pageNo + ", pageSize=" + this.pageSize + ", orderBy=" + this.orderBy + ", status=" + this.status + ", freeFlag="
                + this.freeFlag + "]";
    }

}
