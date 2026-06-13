package com.naiterui.ehp.bs.patient.vo.activity;

import java.io.Serializable;

/**
 * 物流提示信息
 * @author zhoupeipei
 */
public class ActMessageVO implements Serializable {
    /**
    	 * 
    	 */
    private static final long serialVersionUID = 1L;
    /**
     * 系统时间
     */
    private Long currentTime;
    /**
     * 提示文案
     */
    private String content;

    public ActMessageVO(Long currentTime, String content) {
        this.currentTime = currentTime;
        this.content = content;
    }

    public Long getCurrentTime() {
        return currentTime;
    }

    public void setCurrentTime(Long currentTime) {
        this.currentTime = currentTime;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

}
