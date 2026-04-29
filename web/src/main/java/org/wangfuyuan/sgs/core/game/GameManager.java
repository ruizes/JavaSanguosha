package org.wangfuyuan.sgs.core.game;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.wangfuyuan.sgs.core.card.AbstractCard;
import org.wangfuyuan.sgs.core.player.AbstractPlayer;

public class GameManager {
    private static GameManager instance;
    private List<AbstractPlayer> playerList;
    private List<AbstractCard> cardList;
    private List<AbstractCard> gcList;
    private List<GameEventListener> listeners;
    private List<String> messages;
    private boolean gameOver;
    private String gameOverMessage;
    private int currentPlayerIndex;

    private GameManager() {
        playerList = new ArrayList<AbstractPlayer>();
        cardList = new ArrayList<AbstractCard>();
        gcList = new ArrayList<AbstractCard>();
        listeners = new CopyOnWriteArrayList<GameEventListener>();
        messages = new CopyOnWriteArrayList<String>();
        gameOver = false;
        currentPlayerIndex = 0;
    }

    public static GameManager getInstance() {
        if (instance == null) {
            instance = new GameManager();
        }
        return instance;
    }

    public static void reset() {
        instance = new GameManager();
    }

    public void addListener(GameEventListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(GameEventListener listener) {
        listeners.remove(listener);
    }

    public void fireEvent(GameEvent event) {
        for (GameEventListener listener : listeners) {
            listener.onEvent(event);
        }
    }

    public void notifyPlayerUpdate(AbstractPlayer player) {
        GameEvent event = new GameEvent(GameEvent.EventType.PLAYER_UPDATE, player);
        fireEvent(event);
    }

    public void notifyPlayerCardsUpdate(AbstractPlayer player) {
        GameEvent event = new GameEvent(GameEvent.EventType.CARDS_UPDATE, player);
        fireEvent(event);
    }

    public void notifyViewRefresh() {
        GameEvent event = new GameEvent(GameEvent.EventType.VIEW_REFRESH, this);
        fireEvent(event);
    }

    public void addMessage(String msg) {
        messages.add(msg);
        GameEvent event = new GameEvent(GameEvent.EventType.MESSAGE, this);
        event.setMessage(msg);
        fireEvent(event);
        System.out.println(msg);
    }

    public List<String> getMessages() {
        return new ArrayList<String>(messages);
    }

    public void clearMessages() {
        messages.clear();
    }

    public void gameOver(String message) {
        this.gameOver = true;
        this.gameOverMessage = message;
        addMessage("游戏结束: " + message);
        GameEvent event = new GameEvent(GameEvent.EventType.GAME_OVER, this);
        event.setMessage(message);
        fireEvent(event);
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public String getGameOverMessage() {
        return gameOverMessage;
    }

    public AbstractCard getOneCard() {
        if (cardList.isEmpty()) {
            List<AbstractCard> newCards = new ArrayList<AbstractCard>();
            for (AbstractCard card : gcList) {
                newCards.add(card);
            }
            cardList.addAll(newCards);
            gcList.clear();
        }

        if (cardList.isEmpty()) {
            return null;
        }

        AbstractCard c = cardList.get(0);
        cardList.remove(0);
        return c;
    }

    public void addToGcList(AbstractCard card) {
        gcList.add(card);
    }

    public List<AbstractPlayer> getPlayerList() {
        return playerList;
    }

    public void setPlayerList(List<AbstractPlayer> playerList) {
        this.playerList = playerList;
    }

    public List<AbstractCard> getCardList() {
        return cardList;
    }

    public void setCardList(List<AbstractCard> cardList) {
        this.cardList = cardList;
    }

    public List<AbstractCard> getGcList() {
        return gcList;
    }

    public void setGcList(List<AbstractCard> gcList) {
        this.gcList = gcList;
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public void setCurrentPlayerIndex(int currentPlayerIndex) {
        this.currentPlayerIndex = currentPlayerIndex;
    }

    public void startGame() {
        gameOver = false;
        messages.clear();
        addMessage("游戏开始！");
        GameEvent event = new GameEvent(GameEvent.EventType.GAME_START, this);
        fireEvent(event);

        if (!playerList.isEmpty()) {
            playerList.get(0).process();
        }
    }
}
