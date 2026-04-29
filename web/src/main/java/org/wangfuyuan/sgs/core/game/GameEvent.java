package org.wangfuyuan.sgs.core.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.wangfuyuan.sgs.core.card.AbstractCard;
import org.wangfuyuan.sgs.core.player.AbstractPlayer;

public class GameEvent {
    public enum EventType {
        PLAYER_UPDATE,
        CARDS_UPDATE,
        VIEW_REFRESH,
        SELECT_CARD,
        SELECT_PLAYER,
        MESSAGE,
        GAME_OVER,
        GAME_START,
        USE_CARD,
        USE_SKILL
    }

    private EventType type;
    private Object source;
    private Map<String, Object> data;
    private String message;

    public GameEvent(EventType type, Object source) {
        this.type = type;
        this.source = source;
        this.data = new HashMap<String, Object>();
    }

    public EventType getType() {
        return type;
    }

    public Object getSource() {
        return source;
    }

    public void setData(String key, Object value) {
        this.data.put(key, value);
    }

    public Object getData(String key) {
        return this.data.get(key);
    }

    public Map<String, Object> getAllData() {
        return this.data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
