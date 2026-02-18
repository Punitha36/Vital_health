package com.example.sqlchallenge.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParticipationRequest {
    private String name;
    private String regNo;
    private String email;
}
