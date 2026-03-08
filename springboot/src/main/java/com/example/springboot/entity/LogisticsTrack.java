package com.example.springboot.entity;

import lombok.Data;

/**
 * 物流轨迹实体类
 */
@Data
public class LogisticsTrack {
    private String time;  // 时间
    private String location;  // 位置
    private String status;  // 状态描述
    private Double longitude;  // 经度（用于地图显示）
    private Double latitude;  // 纬度（用于地图显示）
}
