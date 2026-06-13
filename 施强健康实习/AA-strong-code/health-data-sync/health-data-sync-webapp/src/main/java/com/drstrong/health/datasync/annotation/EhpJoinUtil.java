package com.drstrong.health.datasync.annotation;

import cn.hutool.core.annotation.AnnotationUtil;
import com.drstrong.health.datasync.model.ehp.entity.RecomAuditLog;
import com.drstrong.health.datasync.model.hainanehp.entity.HaiNanDrMedicationRecom;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class EhpJoinUtil {


    public static List<EhpJoin> getEhpJoinFields(Class<?> clazzF,Class<?> clazzT){
        List<EhpJoin> rList = new ArrayList<>();
        Field[] fields = clazzF.getDeclaredFields();
        for (Field field : fields) {
            EhpJoins ehpJoinList =  AnnotationUtil.getAnnotation(field,EhpJoins.class);
            if (ehpJoinList == null) continue;
            for (EhpJoin ehpJoin:ehpJoinList.value()){
               if (ehpJoin.clazz() == clazzT) rList.add(ehpJoin);
            }
        }
        return rList;
    }

    public static void main(String[] args) {
        List<EhpJoin> rList = getEhpJoinFields(RecomAuditLog.class, HaiNanDrMedicationRecom.class);
        for (EhpJoin ehpJoin : rList) {
            System.out.println(ehpJoin.value()+":"+ehpJoin.clazz());
        }
    }

}
