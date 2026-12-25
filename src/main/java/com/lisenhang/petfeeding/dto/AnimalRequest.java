package com.lisenhang.petfeeding.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 动物档案新增/修改请求。
 * 只有业务字段，所属站台必须真实存在，由 Service 校验。
 */
public class AnimalRequest {

    @NotNull(message = "请选择所属站台")
    private Long stationId;

    @NotBlank(message = "动物昵称不能为空")
    @Size(max = 32, message = "动物昵称不能超过 32 个字符")
    private String animalName;

    @NotBlank(message = "请选择动物种类")
    @Size(max = 16, message = "动物种类不能超过 16 个字符")
    private String species;

    @Size(max = 8, message = "性别不能超过 8 个字符")
    private String gender = "未知";

    private Boolean sterilized = Boolean.FALSE;
    private Boolean vaccinated = Boolean.FALSE;

    @Size(max = 255, message = "健康备注不能超过 255 个字符")
    private String healthNote;

    private Boolean adoptable = Boolean.FALSE;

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
}
