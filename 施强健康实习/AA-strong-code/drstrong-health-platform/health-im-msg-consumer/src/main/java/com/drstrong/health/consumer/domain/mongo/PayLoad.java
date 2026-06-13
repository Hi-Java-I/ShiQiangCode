package com.drstrong.health.consumer.domain.mongo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @description: 消息内容
 * @author: xushaohua
 * @date: 2021-8-17
 */
@Data
public class PayLoad implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 发送人username
     */
    private String from;

    /**
     * 接收人的username或者接收group的ID
     */
    private String to;

    /**
     * 自定义扩展属性
     */
    private Map<String, Object> ext;

    /**
     * 回执消息ID
     */
    private Long ack_message_id;

    /**
     * 修改消息ID
     */
    private Long edit_message_id;


    /**
     * 消息体，不同类型的返回不一样
     * 文本类型消息
     * "bodies": [
     *    {
     *        "msg":"welcome to easemob!",
     *        "type":"txt"
     *    }
     * ]
     *
     * 图片类型消息:"bodies": [
     *    {
     *        "file_length":128827, // 图片附件大小（单位：字节）
     *        "filename":"test1.jpg",
     *        "secret":"DRGM8OZrEeO1vafuJSo2IjHBeK", //在上传图片后会返回字符串，只有含有secret才能够下载此图片
     *        "size":{"height":1325,"width":746},
     *        "type":"img",
     *     	"url":"https://a1.easemob.com/easemob-demo/chatdemoui/chatfiles/65e54a4a-fd0b-11e3-b821-ebde7b50cc4b",
     *     	// 上传图片消息地址，在上传成功后会返回UUID
     *    }
     * ]
     *
     * 地址位置类型消息: "bodies": [
     *    {
     *        "addr":"西城区西便门桥 ",
     *        "lat":39.9053, // 纬度
     *        "lng":116.36302, // 经度
     *        "type":"loc"
     *    }
     * ]
     *
     * 语音类型消息: "bodies": [
     *    {
     *        "file_length":6630,
     *        "filename":"test1.amr",
     *        "length":10, // 语音时间（单位：秒）
     *        "secret":"DRGM8OZrEeO1vafuJSo2IjHBeKlIhDp0GCnFu54xOF3M6KLr",
     *        "type":"audio",
     *     	"url":"https://a1.easemob.com/easemob-demo/chatdemoui/chatfiles/0637e55a-f606-11e3-ba23-51f25fd1215b"
     *    }
     * ]
     *
     * 视频类型消息:
     * "bodies": [
     *    {
     *        "file_length": 58103,
     *        "filename": "1418105136313.mp4",
     *        "length": 10,
     *        "secret": "VfEpSmSvEeS7yU8dwa9rAQc-DIL2HhmpujTNfSTsrDt6eNb_",
     *        "size":{"height":480,"width":360},
     *        "thumb": "https://a1.easemob.com/easemob-demo/chatdemoui/chatfiles/67279b20-7f69-11e4-8eee-21d3334b3a97",
     *        "thumb_secret": "ZyebKn9pEeSSfY03ROk7ND24zUf74s7HpPN1oMV-1JxN2O2I",
     *        "type": "video",
     *         "url": "https://a1.easemob.com/easemob-demo/chatdemoui/chatfiles/671dfe30-7f69-11e4-ba67-8fef0d502f46"
     *    }
     * ]
     *
     * 文件类型消息:  "bodies": [
     *    {
     *        "file_length":3279,
     *        "filename":"record.md",
     *        "secret":"2RNXCgeeEee2caV-fSQ1btZXJH4cgr2admVXn560He2PD3RX",
     *        "type":"file",
     *        "url":"https://a1.easemob.com/sxqxwdong/mychatdemo/chatfiles/d9135700-079e-11e7-b000-a7039876610f"
     *    }
     * ]
     */
    private List<Map<String, Object>> bodies;
}
