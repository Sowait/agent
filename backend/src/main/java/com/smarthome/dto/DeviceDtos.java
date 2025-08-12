package com.smarthome.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeviceDtos {
    @Data
    public static class CreateDeviceRequest {
        @NotBlank
        private String name;
        @NotBlank
        private String type; // light, air_conditioner, curtain, socket, sensor
        @NotNull
        private Long roomId;
        private String imageUrl;
    }

    @Data
    public static class ControlDeviceRequest {
        @NotNull
        private Long deviceId;
        @NotBlank
        private String action; // power_on, power_off, set_property
        private String properties; // JSON字符串，如{"brightness":80}
    }
}