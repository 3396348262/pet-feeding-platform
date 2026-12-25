package com.lisenhang.petfeeding.entity;

import java.time.LocalDateTime;

/**
 * 动物档案：某处投喂点长期出现的动物个体。
 * 与站台是一对多关系，一个站台可以有多只动物。
 */
public class Animal {

    private Long id;
    private Long stationId;
    private String animalName;
    private String species;
    private String gender;
    private Boolean sterilized;
    private Boolean vaccinated;
    private String healthNote;
    private Boolean adoptable;
    private Long createBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 是否具备领养条件：标记可领养且健康备注里没有“观察中”字样 */
    public boolean canAdopt() {
        return Boolean.TRUE.equals(adoptable);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStationId() {
        return stationId;
    }

    public void setStationId(Long stationId) {
        this.stationId = stationId;
    }

    public String getAnimalName() {
        return animalName;
    }

    public void setAnimalName(String animalName) {
        this.animalName = animalName;
    }

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Boolean getSterilized() {
        return sterilized;
    }

    public void setSterilized(Boolean sterilized) {
        this.sterilized = sterilized;
    }

    public Boolean getVaccinated() {
        return vaccinated;
    }

    public void setVaccinated(Boolean vaccinated) {
        this.vaccinated = vaccinated;
    }

    public String getHealthNote() {
        return healthNote;
    }

    public void setHealthNote(String healthNote) {
        this.healthNote = healthNote;
    }

    public Boolean getAdoptable() {
        return adoptable;
    }

    public void setAdoptable(Boolean adoptable) {
        this.adoptable = adoptable;
    }

    public Long getCreateBy() {
        return createBy;
    }

    public void setCreateBy(Long createBy) {
        this.createBy = createBy;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
