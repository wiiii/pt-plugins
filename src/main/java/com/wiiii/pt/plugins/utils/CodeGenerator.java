package com.wiiii.pt.plugins.utils;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;


public class CodeGenerator {

    public static void main(String[] args) {

        FastAutoGenerator.create("jdbc:mysql://192.168.1.77:3306/nexusphp?useUnicode=true&characterEncoding=UTF-8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai",
                        "nexusphp",
                        "nexusphp")
                .globalConfig(builder -> builder
                        .author("wiiii")
                        .outputDir(System.getProperty("user.dir") + "/src/main/java") // Java 文件输出目录
                )
                .packageConfig(builder -> builder
                        .parent("com.wiiii.pt.plugins")
                        .entity("entity.nexus")
                        .mapper("mapper")
                        .service("service.nexus")
                        .serviceImpl("service.nexus.impl")
                        .xml("mapper") // 生成到 resources/mapper 目录下（不需要加 resources 前缀）
                )
                .strategyConfig(builder -> builder
                        .addInclude("users")
                        .addTablePrefix("t_")
                        .entityBuilder()
                        .enableLombok()
                )
                .templateConfig(builder -> builder
                        .mapper(System.getProperty("user.dir") + "/src/main/resources/mapper")) // ✅ 指定 XML 输出路径
                .execute();

    }

}
