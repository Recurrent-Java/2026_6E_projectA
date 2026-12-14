package com.recurrent.projectA.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class MemberListDto {

    private Integer memberId;
    private String name;
    private String email;
    private String phone;
    private String address;
    private LocalDate registeredDate;
    private List<String> allergy;
}