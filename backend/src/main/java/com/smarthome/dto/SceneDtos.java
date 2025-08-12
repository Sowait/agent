package com.smarthome.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SceneDtos {
    @Data
    public static class CreateSceneRequest {
        @NotBlank
        private String name;
        private String description;
        private String icon;
        @NotNull
        private Long userId;
        private String actions; // JSON数组字符串
    }

    @Data
    public static class ExecuteSceneRequest {
        @NotNull
        private Long sceneId;
    }
}