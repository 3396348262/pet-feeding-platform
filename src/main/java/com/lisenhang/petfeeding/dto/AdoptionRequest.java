package com.lisenhang.petfeeding.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 领养公告新增/修改请求。
 * 公告必须挂在一只已登记的动物档案上，避免出现“无主公告”。
 */
public class AdoptionRequest {

    @NotNull(message = "请选择要领养的动物")
    private Long animalId;

    @NotBlank(message = "公告标题不能为空")
    @Size(max = 64, message = "公告标题不能超过 64 个字符")
    private String title;

    @Size(max = 600, message = "公告正文不能超过 600 个字符")
    private String description;

    @NotBlank(message = "请留下联系方式")
    @Size(max = 64, message = "联系方式不能超过 64 个字符")
    private String contact;

    private String status = "OPEN";

    public Long getAnimalId() {
        return animalId;
    }

    public void setAnimalId(Long animalId) {
        this.animalId = animalId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
