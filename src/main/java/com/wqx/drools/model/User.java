package com.wqx.drools.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Long id;
    private String name;
    private int points;
    private boolean vip;

    public void addPoints(int points) {
        this.points += points;
    }

    public User(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    // 其他getter和setter
}