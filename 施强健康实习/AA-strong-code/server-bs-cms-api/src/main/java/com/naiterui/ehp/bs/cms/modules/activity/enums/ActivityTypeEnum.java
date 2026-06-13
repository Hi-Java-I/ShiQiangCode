package com.naiterui.ehp.bs.cms.modules.activity.enums;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

public enum ActivityTypeEnum {



        ONLINE(0,"线上临观"),
        OFFLINE(1,"线下临观"),
        COMPOSITE(2,"综合临观"),
    ;

        private Integer status;
        private String desc;

    ActivityTypeEnum(Integer status, String desc) {
            this.status = status;
            this.desc = desc;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }

        public String getDesc() {
            return desc;
        }

        public void setDesc(String desc) {
            this.desc = desc;
        }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(ActivityTypeEnum.values()).filter(x -> Objects.equals(value, x.getStatus())).findFirst()
                .map(ActivityTypeEnum::getDesc).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }




}
