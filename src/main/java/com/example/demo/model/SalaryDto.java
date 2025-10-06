package com.example.demo.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class SalaryDto {
    private String position;
    private double salaryAmount;
    private String currency;
}
