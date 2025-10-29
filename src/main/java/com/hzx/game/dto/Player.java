package com.hzx.game.dto;

import lombok.Data;

@Data
public class Player {
    private long id;
    private long x;
    private long y;
    private long hp = 100;

    public Player(long id) {
        this.id = id;
    }

}
