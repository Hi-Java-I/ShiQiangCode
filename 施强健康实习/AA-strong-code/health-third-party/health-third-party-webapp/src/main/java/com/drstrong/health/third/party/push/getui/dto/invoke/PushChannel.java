package com.drstrong.health.third.party.push.getui.dto.invoke;

import com.drstrong.health.third.party.push.getui.dto.invoke.android.AndroidDTO;
import com.drstrong.health.third.party.push.getui.dto.invoke.harmony.HarmonyDTO;
import com.drstrong.health.third.party.push.getui.dto.invoke.ios.IosDTO;

public class PushChannel {

    /**
     * ios通道推送消息内容
     */
    private IosDTO ios;
    /**
     * android通道推送消息内容
     */
    private AndroidDTO android;
    /**
     * harmony通道推送消息内容
     */
    private HarmonyDTO harmony;

    public static class AndroidMessage {

    }

    public IosDTO getIos() {
        return ios;
    }

    public void setIos(IosDTO ios) {
        this.ios = ios;
    }

    public AndroidDTO getAndroid() {
        return android;
    }

    public void setAndroid(AndroidDTO android) {
        this.android = android;
    }

    public HarmonyDTO getHarmony() {
        return harmony;
    }

    public void setHarmony(HarmonyDTO harmony) {
        this.harmony = harmony;
    }

    @Override
    public String toString() {
        return "PushChannel{" +
                "ios=" + ios +
                ", android=" + android +
                ", harmony=" + harmony +
                '}';
    }
}
