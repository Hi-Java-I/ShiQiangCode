package com.naiterui.ehp.bs.cms.common.utils;

import lombok.Getter;

/**
 * 常量
 */
public class Constant {
    /**
     * 超级管理员角色id 用户ID
     */
    public static final long SUPER_ADMIN = 1L;

    /**
     * 菜单类型
     */
    @Getter
    public enum MenuType {
        /**
         * 目录
         */
        CATALOG(0),
        /**
         * 菜单
         */
        MENU(1),
        /**
         * 按钮
         */
        BUTTON(2);

        private final int value;

        MenuType(int value) {
            this.value = value;
        }

    }

}
