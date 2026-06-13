package com.drstrong.health.im;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * @description:
 * @author: xushaohua
 * @date:
 */
@Document("student")
@Data
public class Student {
    private String name;

    private String sex;

    private int age;

    private Long height;

    private Long weight;

    private String content;
}
