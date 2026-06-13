package com.drstrong.health.third.party.push.getui.dto.invoke.android;

import com.google.gson.annotations.SerializedName;
import com.drstrong.health.third.party.enums.GeTuiCommonEnum;

public class GTNotification {
    /**
     * 第三方厂商通知标题，长度 ≤ 50
     */
    private String title;
    /**
     * 第三方厂商通知内容，长度 ≤ 256
     */
    private String body;
    private String big_text;
    private String big_image;
    private String logo;
    private String logo_url;
    private String channel_id;
    private String channel_name;
    private String channel_level;

    /**
     * 鸿蒙通知渠道类型
     */
    private String slot_type;
    /**
     * @see GeTuiCommonEnum.ClickTypeEnum
     * 点击通知后续动作,
     * 目前支持5种后续动作，
     * intent：打开应用内特定页面，
     * url：打开网页地址，
     * payload：启动应用加自定义消息内容，
     * startapp：打开应用首页，
     * none：纯通知，无后续动作
     */
    private String click_type;

    /**
     * 点击通知打开应用特定页面，长度 ≤ 4096;
     * 示例：intent:#Intent;component=你的包名/你要打开的 activity 全路径;S.parm1=value1;S.parm2=value2;end
     */
    private String intent;

    /**
     * 鸿蒙平台点击动作 <br><br/>
     * 示例：{"deviceId":"","bundleName":"com.getui.push","abilityName":"TestAbility","uri":"https://www.test.com:8080/push/test","action":"com.test.action","parameters":{"name":"Getui","age":12}}
     */
    private String want;

    /**
     * 点击通知打开链接，长度 ≤ 1024
     */
    private String url;
    /**
     * 点击通知加自定义消息，长度 ≤ 3072
     */
    private String payload;
    /**
     * 消息覆盖使用，两条消息的notify_id相同，新的消息会覆盖老的消息
     */
    private String notify_id;

    /**
     * 自定义铃声，请填写文件名，不包含后缀名(需要在客户端开发时嵌入)，个推通道下发有效
     * 客户端SDK最低要求 2.14.0.0
     */
    private String ring_name;
    /**
     * 角标, 必须大于0, 个推通道下发有效
     * 此属性目前仅针对华为 EMUI 4.1 及以上设备有效
     * 角标数字数据会和之前角标数字进行叠加；
     * 举例：角标数字配置1，应用之前角标数为2，发送此角标消息后，应用角标数显示为3。
     * 客户端SDK最低要求 2.14.0.0
     */
    private String badge_add_num;

    /**
     * 消息折叠分组，设置成相同thread_id的消息会被折叠（仅支持个推渠道下发的安卓消息）。
     * 目前与iOS的thread_id设置无关，安卓和iOS需要分别设置。
     */
    private String thread_id;

    /**
     * 消息重弹次数，0代表不重弹，若要设置消息重弹则必须大于1，上限3次。
     */
    private Integer redisplay_freq;

    /**
     * 消息重弹间隔（单位小时），仅当重弹次数大于0时才生效，代表每次消息重弹之间的最小间隔。
     * 由于重弹依赖SDK登录动作，因此实际的重弹间隔可能会大于设置的最小间隔。
     * 0代表登录即弹，大于0即忽略在最小间隔内的登录重弹动作，上限为24小时
     */
    private Integer redisplay_duration;

    /**
     * 消息分类
     */
    private String category;

    /**
     * 角标数字
     */
    private Integer bagde_num;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getBig_text() {
        return big_text;
    }

    public void setBig_text(String big_text) {
        this.big_text = big_text;
    }

    public String getBig_image() {
        return big_image;
    }

    public void setBig_image(String big_image) {
        this.big_image = big_image;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getLogo_url() {
        return logo_url;
    }

    public void setLogo_url(String logo_url) {
        this.logo_url = logo_url;
    }

    public String getChannel_id() {
        return channel_id;
    }

    public void setChannel_id(String channel_id) {
        this.channel_id = channel_id;
    }

    public String getChannel_name() {
        return channel_name;
    }

    public void setChannel_name(String channel_name) {
        this.channel_name = channel_name;
    }

    public String getChannel_level() {
        return channel_level;
    }

    public void setChannel_level(String channel_level) {
        this.channel_level = channel_level;
    }

    public String getSlot_type() {
        return slot_type;
    }

    public void setSlot_type(String slot_type) {
        this.slot_type = slot_type;
    }

    public String getClick_type() {
        return click_type;
    }

    public void setClick_type(String click_type) {
        this.click_type = click_type;
    }

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public String getWant() {
        return want;
    }

    public void setWant(String want) {
        this.want = want;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public String getNotify_id() {
        return notify_id;
    }

    public void setNotify_id(String notify_id) {
        this.notify_id = notify_id;
    }

    public String getRing_name() {
        return ring_name;
    }

    public void setRing_name(String ring_name) {
        this.ring_name = ring_name;
    }

    public String getBadge_add_num() {
        return badge_add_num;
    }

    public void setBadge_add_num(String badge_add_num) {
        this.badge_add_num = badge_add_num;
    }

    public String getThread_id() {
        return thread_id;
    }

    public void setThread_id(String thread_id) {
        this.thread_id = thread_id;
    }

    public Integer getRedisplay_freq() {
        return redisplay_freq;
    }

    public void setRedisplay_freq(Integer redisplay_freq) {
        this.redisplay_freq = redisplay_freq;
    }

    public Integer getRedisplay_duration() {
        return redisplay_duration;
    }

    public void setRedisplay_duration(Integer redisplay_duration) {
        this.redisplay_duration = redisplay_duration;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getBagde_num() {
        return bagde_num;
    }

    public void setBagde_num(Integer bagde_num) {
        this.bagde_num = bagde_num;
    }

    @Override
    public String toString() {
        return "GTNotification{" +
                "title='" + title + '\'' +
                ", body='" + body + '\'' +
                ", bigText='" + big_text + '\'' +
                ", bigImage='" + big_image + '\'' +
                ", logo='" + logo + '\'' +
                ", logoUrl='" + logo_url + '\'' +
                ", channelId='" + channel_id + '\'' +
                ", channelName='" + channel_name + '\'' +
                ", channelLevel='" + channel_level + '\'' +
                ", slotType='" + slot_type + '\'' +
                ", clickType='" + click_type + '\'' +
                ", intent='" + intent + '\'' +
                ", want='" + want + '\'' +
                ", url='" + url + '\'' +
                ", payload='" + payload + '\'' +
                ", notifyId='" + notify_id + '\'' +
                ", ringName='" + ring_name + '\'' +
                ", badgeAddNum='" + badge_add_num + '\'' +
                ", threadId='" + thread_id + '\'' +
                ", redisplayFreq=" + redisplay_freq +
                ", redisplayDuration=" + redisplay_duration +
                ", category='" + category + '\'' +
                '}';
    }
}
