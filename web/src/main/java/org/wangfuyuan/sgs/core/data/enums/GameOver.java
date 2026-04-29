package org.wangfuyuan.sgs.core.data.enums;

public enum GameOver {
    ZHUGONG_WIN("主公获胜"),
    FANZEI_WIN("反贼获胜"),
    NEIJIAN_WIN("内奸获胜");

    private final String message;

    GameOver(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
