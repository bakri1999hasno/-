package com.example.ahmad1234.Dto;

import lombok.Data;
import org.antlr.v4.runtime.misc.NotNull;

@Data
public class OrderRequest {

    private Long productId;



    private Integer quantity;

    private Double productPrice;
}