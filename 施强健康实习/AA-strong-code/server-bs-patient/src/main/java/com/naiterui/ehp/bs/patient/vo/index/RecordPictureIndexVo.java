package com.naiterui.ehp.bs.patient.vo.index;

public class RecordPictureIndexVo {

    public String url;
    public String picUuid;

    public String getUrl() {
        return this.url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getPicUuid() {
        return this.picUuid;
    }

    public void setPicUuid(String picUuid) {
        this.picUuid = picUuid;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof RecordPictureIndexVo) {
            RecordPictureIndexVo pic = (RecordPictureIndexVo) obj;
            return this.picUuid.equals(pic.picUuid);
        }
        return super.equals(obj);
    }

    @Override
    public int hashCode() {
        return this.picUuid.hashCode();

    }

    @Override
    public String toString() {
        return "Picture [url=" + this.url + ", picUuid=" + this.picUuid + "]";
    }

}
