package com.lisenhang.petfeeding.dto;

import com.lisenhang.petfeeding.entity.Animal;

import java.time.format.DateTimeFormatter;

/**
 * 动物档案展示对象：把所属站台名称一并带出去，前端不用再查一次。
 */
public class AnimalVO {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private Long id;
    private Long stationId;
    private String stationName;
    private String animalName;
    private String species;
    private String gender;
    private Boolean sterilized;
    private Boolean vaccinated;
    private String healthNote;
    private Boolean adoptable;
    private String createTime;

    public static AnimalVO of(Animal animal, String stationName) {
        AnimalVO vo = new AnimalVO();
        vo.id = animal.getId();
        vo.stationId = animal.getStationId();
        vo.stationName = stationName;
        vo.animalName = animal.getAnimalName();
        vo.species = animal.getSpecies();
        vo.gender = animal.getGender();
        vo.sterilized = Boolean.TRUE.equals(animal.getSterilized());
        vo.vaccinated = Boolean.TRUE.equals(animal.getVaccinated());
        vo.healthNote = animal.getHealthNote() == null ? "" : animal.getHealthNote();
        vo.adoptable = Boolean.TRUE.equals(animal.getAdoptable());
        vo.createTime = animal.getCreateTime() == null ? "" : animal.getCreateTime().format(DATE_FORMATTER);
        return vo;
    }

    public Long getId() {
        return id;
    }

    public Long getStationId() {
        return stationId;
    }

    public String getStationName() {
        return stationName;
    }

    public String getAnimalName() {
        return animalName;
    }

    public String getSpecies() {
        return species;
    }

    public String getGender() {
        return gender;
    }

    public Boolean getSterilized() {
        return sterilized;
    }

    public Boolean getVaccinated() {
        return vaccinated;
    }

    public String getHealthNote() {
        return healthNote;
    }

    public Boolean getAdoptable() {
        return adoptable;
    }

    public String getCreateTime() {
        return createTime;
    }
}
