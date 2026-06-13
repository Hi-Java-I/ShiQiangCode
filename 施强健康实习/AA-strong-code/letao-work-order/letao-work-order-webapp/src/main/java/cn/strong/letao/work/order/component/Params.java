package cn.strong.letao.work.order.component;

import java.util.HashMap;
import java.util.Map;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/22 11:04.
 */
public class Params {

    public static Params create() {
        return new Params();
    }

    private final Map<String, String> paramMap;

    public Params(Map<String, String> paramMap) {
        this.paramMap = paramMap;
    }



    public Params() {
        this.paramMap = new HashMap<>();
    }

    public Params setUsername(String username) {
        paramMap.put("username", username);
        return this;
    }

    public Params setExpiretime(String expiretime) {
        paramMap.put("expiretime", expiretime);
        return this;
    }

    public Params setHref(String href) {
        paramMap.put("href", href);
        return this;
    }

    public Params setSessionId(String sessionId) {
        paramMap.put("sessionId", sessionId);
        return this;
    }

    public Params setDoctorId(String doctorId) {
        paramMap.put("doctorId", doctorId);
        return this;
    }

    public Params setPatientId(String patientId) {
        paramMap.put("patientId", patientId);
        return this;
    }

    public Params setTitle(String title) {
        paramMap.put("title", title);
        return this;
    }

    public Params setJobName(String jobName) {
        paramMap.put("jobName", jobName);
        return this;
    }

    public Params setToUserType(Integer toUserType) {
        paramMap.put("toUserType", toUserType + "");
        return this;
    }

    public Map<String, String> getParamMap() {
        return paramMap;
    }
}
