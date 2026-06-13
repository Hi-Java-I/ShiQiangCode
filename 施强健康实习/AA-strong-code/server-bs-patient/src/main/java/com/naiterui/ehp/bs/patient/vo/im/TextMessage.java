package com.naiterui.ehp.bs.patient.vo.im;

public class TextMessage extends Message {

    private String content;

    public TextMessage(Integer lastPlatform, String sessionId, Long fromId, Long toId, String content) {
        super(lastPlatform, sessionId, fromId, toId, Message.MESSAGE_TYPE_TEXT);
        this.content = content;
    }

    public TextMessage(Long fromId, Long toId, String content) {
        super(null, null, fromId, toId, Message.MESSAGE_TYPE_TEXT);
        this.content = content;
    }

    public String getContent() {
        return this.content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Override
    public String toString() {
        return "TextMessage{" +
                "content='" + content + '\'' +
                '}';
    }
}
