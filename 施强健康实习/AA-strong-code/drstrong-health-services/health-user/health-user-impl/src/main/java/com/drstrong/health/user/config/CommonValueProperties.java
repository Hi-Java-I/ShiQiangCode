package com.drstrong.health.user.config;

import com.alibaba.fastjson.JSON;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;

/**
 * @author: wuheng
 * @decription: 公共配置类
 * @date: 2025/3/4 12:00
 */
@Component
@Getter
@Setter
public class CommonValueProperties {

    /**
     * 用药间隔天数 --  用于随访周期计算开始结束时间使用
     *
     * 7
     */
    @Value("${patient.follow.phase.interval.day:7}")
    private Long medicationIntervalDays;


    /**
     * key  skuCode
     * value type
     */
    @Value("#{${medicine.sku.code.type:{\"M24041226342-102\":1,\"M24041226344-104\":1,\"M24041226343-103\":1}}}")
    private HashMap<String, String> skuCodeTypeMap;

    /**
     * key  skuName
     * value type
     */
    @Value("#{${medicine.sku.name.type:{\"施强西药 风油精 13毫克/瓶\":1, \"施强西药 风油精 713毫克/瓶\":1, \"施强西药 风油精 813毫克/瓶\":1}}}")
    private HashMap<String, String> skuNameTypeMap;

    /**
     * key  type
     * value List<SkuCode>
     */
    @Value("#{${medicine.sku.type.code:{1:\"['M24041226342-102','M24041226344-104','M24041226343-103']\",2:\"['skucode2','skucode4']\"}}}")
    private HashMap<String, String> typeSkuCodeMap;

    /**
     * key  type
     * value List<SkuCode>
     */
    @Value("#{${medicine.sku.type.name:{1:\"['施强西药 风油精 13毫克/瓶','施强西药 风油精 713毫克/瓶','施强西药 风油精 813毫克/瓶']\",2:\"['skuname3','skuname4']\"}}}")
    private HashMap<String, String> typeSkuNameMap;

    /**
     * 用药周期增加天数
     *
     * 2
     */
    @Value("${follow.phase.medication.add.cycle.day:2}")
    private Integer medicationAddCycleDays;



}
