package com.homework.leave.dto;

import jakarta.validation.constraints.NotBlank;

public class ContactForm {

    @NotBlank(message = "家长姓名不能为空")
    private String name;

    @NotBlank(message = "与学生关系不能为空")
    private String relationship;

    @NotBlank(message = "联系电话不能为空")
    private String phone;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRelationship() {
        return relationship;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
