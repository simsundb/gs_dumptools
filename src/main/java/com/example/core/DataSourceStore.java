package com.example.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DataSourceStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "DATASOURCE.JSON";
    private static class ConfigRoot {
        List<DataSource> datasources;
    }

    /**
     * 如果 conf 目录下不存在 DATASOURCE.JSON，从 classpath（JAR 内或 resources 目录）复制一份出来。
     */
    public static void initializeDefaultConfig() {
        try {
            RuntimeConfig.ensureBundledDefault(FILE_NAME, "/" + FILE_NAME);
        } catch (IOException e) {
            System.err.println("初始化数据源配置失败: " + e.getMessage());
        }
    }

    private static Path getConfigFile() throws IOException {
        return RuntimeConfig.ensureBundledDefault(FILE_NAME, "/" + FILE_NAME);
    }

    public static List<DataSource> load() {
        try {
            Path configFile = getConfigFile();
            try (Reader reader = new InputStreamReader(new FileInputStream(configFile.toFile()), StandardCharsets.UTF_8)) {
            ConfigRoot root = GSON.fromJson(reader, ConfigRoot.class);
            if (root != null && root.datasources != null) {
                return root.datasources;
            }
            }
        } catch (Exception e) {
            System.err.println("加载配置失败: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    public static void save(List<DataSource> list) {
        ConfigRoot root = new ConfigRoot();
        root.datasources = list;
        try {
            Path configFile = getConfigFile();
            RuntimeConfig.writeUtf8Atomically(configFile, GSON.toJson(root));
            System.out.println("配置文件已保存: " + configFile.toAbsolutePath());
        } catch (Exception e) {
            System.err.println("保存配置失败: " + e.getMessage());
        }
    }
}
