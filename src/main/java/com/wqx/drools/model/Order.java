// Order.java
package com.wqx.drools.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private Long id;
    private double amount;
    private double score;
    private User user;

    public void addScore(double score) {
        this.score += score;
    }

    // 构造方法、getter和setter
}


