package com.smarthome.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("devices")
public class Device {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String snCode;
    private String name;
    private String type; // light, air_conditioner, curtain, socket, sensor
    private String brand;
    private String model;
    private String imageUrl;
    private Long roomId;
    private Long userId;
    private Integer status; // 0-离线，1-在线
    private Integer powerStatus; // 0-关闭，1-开启
    private String properties; // JSON字符串
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}