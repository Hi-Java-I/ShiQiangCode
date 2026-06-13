package com.drstrong.health.assistant.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum UserRoleMapEnum {
    PATIENT(0, 1),
    BD(6, 2),
    DA(7, 3);

    private final Integer huihui;
    private final Integer letao;

    UserRoleMapEnum(Integer huihui, Integer letao) {
        this.huihui = huihui;
        this.letao = letao;
    }

    public static Integer getLetaoByHuihui(Integer huihui) {
        return Arrays.stream(UserRoleMapEnum.values()).filter(x -> Objects.equals(huihui, x.getHuihui())).findFirst()
                .map(UserRoleMapEnum::getLetao).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static Integer getHuihuiByLetao(Integer letao) {
        return Arrays.stream(UserRoleMapEnum.values()).filter(x -> Objects.equals(letao, x.getLetao())).findFirst()
                .map(UserRoleMapEnum::getHuihui).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static void main(String[] args) {
        System.out.println(getLetaoByHuihui(0));
        System.out.println(getLetaoByHuihui(6));
        System.out.println(getLetaoByHuihui(7));

        System.out.println(getHuihuiByLetao(1));
        System.out.println(getHuihuiByLetao(2));
        System.out.println(getHuihuiByLetao(3));
    }

}
