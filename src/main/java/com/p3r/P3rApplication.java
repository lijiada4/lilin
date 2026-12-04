package com.p3r;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * P3R 官方网站 —— 启动类
 *
 * @MapperScan 指定 dao 接口所在包，这样每个 Dao 上就不用再单独写 @Mapper 了。
 */
@SpringBootApplication
@MapperScan("com.p3r.dao")
public class P3rApplication {

    public static void main(String[] args) {
        SpringApplication.run(P3rApplication.class, args);
    }

}
