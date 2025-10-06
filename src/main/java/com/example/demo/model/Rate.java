package com.example.demo.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Rate {
    private String no;
    private String effectiveDate;
    private double bid;
    private double ask;
}
