package com.drstrong.health.third.party.push.getui.dto.invoke;

import java.util.ArrayList;
import java.util.List;

/**
 * 接收人
 */
public class Audience {
    private List<String> cid;

    public void addCid(String cid) {
        if (this.cid == null) {
            this.cid = new ArrayList<String>();
        }
        this.cid.add(cid);
    }


    public List<String> getCid() {
        return cid;
    }

    public void setCid(List<String> cid) {
        this.cid = cid;
    }


    @Override
    public String toString() {
        return "Audience{" +
                "cid=" + cid +
                '}';
    }
}