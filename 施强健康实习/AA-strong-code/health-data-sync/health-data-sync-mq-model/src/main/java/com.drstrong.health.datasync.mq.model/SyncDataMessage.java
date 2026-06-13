package com.drstrong.health.datasync.mq.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.common.mq.BaseMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SyncDataMessage<T> extends BaseMessage {
    private static final long serialVersionUID = 8067716405307990175L;
    T data;
    String tableName;
    String tClassName;

    public SyncDataMessage(T data) {
        this.data = data;
        this.tableName = data.getClass().getAnnotation(TableName.class).value();
        this.tClassName = data.getClass().getName();
    }


    public Class<?> classByName() throws ClassNotFoundException {
        return StringUtils.isEmpty(tableName) ? null : Class.forName(tClassName);
    }



}
