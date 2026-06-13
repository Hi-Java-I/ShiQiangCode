package com.naiterui.ehp.bs.cms.modules.supervision.utils;

import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;

/**
 * @Auther: lw
 * @Date: 2020/6/16
 * @Description:
 */
public class ResposeUtil {
    public static ResponseEntity<HisResponseTO> responseEntity(HisResponseTO res){
        if(res == null){
            return ResponseEntity.error("响应为空");
        }else{
            return ResponseEntity.ok(res);
        }
    } 
}