package com.smarthome.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("operation_logs")
public class OperationLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long deviceId;
    private Long sceneId;
    private String operationType; // device_control, scene_execute
    private String operationContent;
    private String oldValue;
    private String newValue;
    private Integer result; // 0-失败 1-成功
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}