package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModelProperty;

public class PatientRecordPictureVo {

        @ApiModelProperty(value = "图片地址")
        public String url;
        @ApiModelProperty(value = "图片UUID")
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


}
