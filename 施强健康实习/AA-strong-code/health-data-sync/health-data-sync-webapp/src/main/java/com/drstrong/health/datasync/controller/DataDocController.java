package com.drstrong.health.datasync.controller;

import cn.hutool.core.annotation.AnnotationUtil;
import cn.hutool.core.lang.Filter;
import cn.hutool.core.util.ClassUtil;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.annotation.EhpJoin;
import com.drstrong.health.datasync.annotation.EhpJoinUtil;
import com.drstrong.health.datasync.annotation.EhpJoins;
import com.drstrong.health.datasync.config.CacheConfig;
import com.drstrong.health.datasync.manage.sync.BaseSyncByImplManage;
import com.drstrong.health.datasync.manage.sync.BaseSyncManage;
import com.drstrong.health.datasync.utils.SpringContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/inner/doc")
public class DataDocController {


    @GetMapping("/syn-manage-map/get-md-table")
    public String getSynManageMdTable(String p,String businessName)   {

      Set<Class<?>>  clazzSet =  ClassUtil.scanPackage(p, new Filter<Class<?>>() {
          @Override
          public boolean accept(Class<?> aClass) {
              return !BaseSyncByImplManage.class.equals(aClass) && !BaseSyncManage.class.equals(aClass);
          }
      });
      StringBuffer tabelHead = new StringBuffer("| 业务 | 同步数据类 | 同步数据模板 | 同步数据来源 | 同步数据目标 | 关联字段 | 备注 | \n");
      tabelHead.append("| ---------- | -------------------- | -------------------- | -------------------- | -------------------- | -------------------- | -------------------- | \n");
        for (Class<?> v : clazzSet) {
            try {
                if (!BaseSyncManage.class.isAssignableFrom(v))continue;
                ParameterizedType parameterizedType = (ParameterizedType)v.getGenericSuperclass();
                Class clazzS = (Class) parameterizedType.getActualTypeArguments()[0];
                Class clazzF = (Class) parameterizedType.getActualTypeArguments()[1];
                Class clazzT = (Class) parameterizedType.getActualTypeArguments()[2];
                String tableNameSource = ((TableName)clazzS.getAnnotation(TableName.class)).value();
                String tableNameFrom = ((TableName)clazzF.getAnnotation(TableName.class)).value();
                String tableNameTo = ((TableName)clazzT.getAnnotation(TableName.class)).value();
                StringBuffer ehpJoinString = new StringBuffer("");

                Field[] fields = clazzS.getDeclaredFields();
                for (Field field : fields) {
                    Set<EhpJoin> ehpJoinList ;
                    if (AnnotationUtil.getAnnotation(field, EhpJoins.class) == null) {
                        ehpJoinList = new HashSet<>();
                    }else {
                        ehpJoinList = Arrays.stream(AnnotationUtil.getAnnotation(field, EhpJoins.class).value()).collect(Collectors.toSet());
                    }
                    EhpJoin ehpJoin = AnnotationUtil.getAnnotation(field, EhpJoin.class);
                    if (ehpJoin!=null)ehpJoinList.add(ehpJoin);
                    for (EhpJoin e : ehpJoinList) {
                        if (e.clazz() == clazzT)
                            ehpJoinString.append("ehp.").append(tableNameSource).append(".").append(field.getName()).append("—").append("hainan_ehp_test1.").append(tableNameTo).append(".").append(e.value()).append("<br />");
                    }
                }
                StringBuffer stringBuffer = new StringBuffer(" | ")
                        .append(businessName)
                        .append(" | ")
                        .append(v.getSimpleName())
                        .append(" | ")
                        .append(clazzS.getSimpleName()).append("(").append("ehp.").append(tableNameSource).append(")")
                        .append(" | ")
                        .append(clazzF.getSimpleName()).append("(").append("ehp.").append(tableNameFrom).append(")")
                        .append(" | ")
                        .append(clazzT.getSimpleName()).append("(").append("hainan_ehp_test1.").append(tableNameTo).append(")")
                        .append(" | ")
                        .append(ehpJoinString)
                        .append(" | ")
                        .append(" | \n");
                System.out.println(stringBuffer);

                tabelHead.append(stringBuffer);
            }catch (Exception e){
                e.printStackTrace();
               log.error("message:{},clazz:{}",e.getMessage(),v.getName());
            }
        }
        return tabelHead.toString();
    }

}
