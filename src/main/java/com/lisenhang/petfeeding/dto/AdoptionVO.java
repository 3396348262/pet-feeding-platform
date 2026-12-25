package com.lisenhang.petfeeding.dto;

import com.lisenhang.petfeeding.entity.Adoption;

import java.time.format.DateTimeFormatter;

/**
 * 领养公告展示对象：公告本身 + 对应动物的昵称/种类 + 所在站台。
 */
public class AdoptionVO {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("MM-dd HH:mm");

    private Long id;
    private Long animalId;
    private String animalName;
    private String species;
    private String stationName;
    private String title;
    private String description;
    private String contact;
    private String status;
    private String statusLabel;
    private String publishTime;

    public static AdoptionVO of(Adoption adoption, String animalName, String species, String stationName) {
        AdoptionVO vo = new AdoptionVO();
        vo.id = adoption.getId();
        vo.animalId = adoption.getAnimalId();
        vo.animalName = animalName;
        vo.species = species;
        vo.stationName = stationName;
        vo.title = adoption.getTitle();
        vo.description = adoption.getDescription() == null ? "" : adoption.getDescription();
        vo.contact = adoption.getContact();
        vo.status = adoption.getStatus();
        vo.statusLabel = labelOf(adoption.getStatus());
        vo.publishTime = adoption.getPublishTime() == null ? "" : adoption.getPublishTime().format(TIME_FORMATTER);
        return vo;
    }

    /** 状态码翻译成中文，前端直接显示 */
    public static String labelOf(String status) {
        if ("DONE".equals(status)) {
            return "已领养";
        }
        if ("CLOSED".equals(status)) {
            return "已下架";
        }
        return "待领养";
    }

    public Long getId() {
        return id;
    }

    public Long getAnimalId() {
        return animalId;
    }

    public String getAnimalName() {
        return animalName;
    }

    public String getSpecies() {
        return species;
    }

    public String getStationName() {
        return stationName;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getContact() {
        return contact;
    }

    public String getStatus() {
        return status;
    }

    public String getStatusLabel() {
        return statusLabel;
    }

    public String getPublishTime() {
        return publishTime;
    }
}
