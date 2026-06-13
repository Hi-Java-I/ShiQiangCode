package com.naiterui.ehp.bs.doctor.vo;


public class RecordPictureIndexVo {

    public String url;
    public String picUuid;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getPicUuid() {
        return picUuid;
    }

    public void setPicUuid(String picUuid) {
        this.picUuid = picUuid;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof RecordPictureIndexVo) {
            RecordPictureIndexVo pic = (RecordPictureIndexVo) obj;
            return picUuid.equals(pic.picUuid);
        }
        return super.equals(obj);
    }

    @Override
    public int hashCode() {
        return picUuid.hashCode();

    }

    @Override
    public String toString() {
        return "Picture [url=" + url + ", picUuid=" + picUuid + "]";
    }

}
