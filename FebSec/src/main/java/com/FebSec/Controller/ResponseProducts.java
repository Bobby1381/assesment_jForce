package com.FebSec.Controller;

import lombok.Data;

@Data
public class ResponseProducts {
    private Long id;
    private String name;
    private Double price;
    private String imageURL;
}
