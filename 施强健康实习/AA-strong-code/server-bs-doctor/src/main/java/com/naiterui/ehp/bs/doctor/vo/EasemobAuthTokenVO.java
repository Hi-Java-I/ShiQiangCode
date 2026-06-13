/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo;

/**
 * 环信客服助手Token VO
 * @author guoyongxiang
 * @since 1.0.0
 */
public class EasemobAuthTokenVO {

    /*
     * token
     */
    private String accessToken;

    /*
     * application
     */
    private String application;

    public EasemobAuthTokenVO() {
        super();
    }

    public EasemobAuthTokenVO(String accessToken, String application) {
        super();
        this.accessToken = accessToken;
        this.application = application;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getApplication() {
        return application;
    }

    public void setApplication(String application) {
        this.application = application;
    }

}
