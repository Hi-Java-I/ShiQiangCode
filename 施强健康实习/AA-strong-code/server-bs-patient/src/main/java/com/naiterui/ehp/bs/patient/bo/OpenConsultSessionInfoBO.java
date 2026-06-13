package com.naiterui.ehp.bs.patient.bo;

/**
 * <pre>
 *     开启会话返回信息
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/3/19 下午3:10
 * @since 1.0.0
 */
public class OpenConsultSessionInfoBO implements java.io.Serializable {
    private static final long serialVersionUID = 4147727355422021062L;
    /**
     * 会话id(mongo)
     */
    private String sessionId;
    /**
     * 会话id(mysql)
     */
    private Long consultSessionId;

    public OpenConsultSessionInfoBO(String sessionId, Long consultSessionId) {
        this.sessionId = sessionId;
        this.consultSessionId = consultSessionId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Long getConsultSessionId() {
        return consultSessionId;
    }

    public void setConsultSessionId(Long consultSessionId) {
        this.consultSessionId = consultSessionId;
    }

    @Override
    public String toString() {
        return "OpenConsultInfoBO{" +
                "sessionId='" + sessionId + '\'' +
                ", consultSessionId=" + consultSessionId +
                '}';
    }
}
