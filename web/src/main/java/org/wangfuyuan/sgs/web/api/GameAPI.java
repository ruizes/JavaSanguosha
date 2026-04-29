package org.wangfuyuan.sgs.web.api;

import com.sun.net.httpserver.HttpExchange;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.wangfuyuan.sgs.config.ConfigLoader;
import org.wangfuyuan.sgs.core.card.AbstractCard;
import org.wangfuyuan.sgs.core.card.CardFactory;
import org.wangfuyuan.sgs.core.data.enums.Country;
import org.wangfuyuan.sgs.core.data.enums.Identity;
import org.wangfuyuan.sgs.core.game.GameEvent;
import org.wangfuyuan.sgs.core.game.GameEventListener;
import org.wangfuyuan.sgs.core.game.GameManager;
import org.wangfuyuan.sgs.core.player.AbstractPlayer;
import org.wangfuyuan.sgs.core.player.Player;
import org.wangfuyuan.sgs.core.player.PlayerInfo;

public class GameAPI implements GameEventListener {
    private Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private List<String> messageBuffer = new ArrayList<String>();
    private boolean gameInitialized = false;

    public GameAPI() {
        GameManager.getInstance().addListener(this);
    }

    @Override
    public void onEvent(GameEvent event) {
        switch (event.getType()) {
            case MESSAGE:
                if (event.getMessage() != null) {
                    messageBuffer.add(event.getMessage());
                }
                break;
            case GAME_OVER:
                messageBuffer.add("游戏结束: " + event.getMessage());
                break;
            default:
                break;
        }
    }

    public String handleRequest(String method, String path, HttpExchange exchange) {
        try {
            if ("GET".equals(method)) {
                return handleGet(path);
            } else if ("POST".equals(method)) {
                return handlePost(path, exchange);
            }
            return createErrorResponse("不支持的方法: " + method);
        } catch (Exception e) {
            e.printStackTrace();
            return createErrorResponse("服务器错误: " + e.getMessage());
        }
    }

    private String handleGet(String path) {
        if (path.equals("/api/players")) {
            return getAllPlayers();
        } else if (path.equals("/api/players/list")) {
            return getPlayerList();
        } else if (path.equals("/api/cards")) {
            return getCardTypes();
        } else if (path.equals("/api/game/state")) {
            return getGameState();
        } else if (path.equals("/api/game/messages")) {
            return getMessages();
        } else if (path.startsWith("/api/player/")) {
            String playerId = path.substring("/api/player/".length());
            return getPlayerInfo(playerId);
        }
        return createErrorResponse("未知的API路径: " + path);
    }

    private String handlePost(String path, HttpExchange exchange) {
        try {
            String body = readRequestBody(exchange);
            Map<String, Object> request = gson.fromJson(body, Map.class);

            if (path.equals("/api/game/init")) {
                return initGame(request);
            } else if (path.equals("/api/game/start")) {
                return startGame();
            } else if (path.equals("/api/game/action")) {
                return handleAction(request);
            }
            return createErrorResponse("未知的API路径: " + path);
        } catch (Exception e) {
            e.printStackTrace();
            return createErrorResponse("处理请求失败: " + e.getMessage());
        }
    }

    private String getAllPlayers() {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        List<String> playerIds = ConfigLoader.getAllPlayerIds();

        for (String id : playerIds) {
            PlayerInfo info = ConfigLoader.loadPlayerInfo(id);
            Map<String, Object> playerMap = new HashMap<String, Object>();
            playerMap.put("id", id);
            playerMap.put("name", info.getName());
            playerMap.put("maxHP", info.getMaxHP());
            playerMap.put("sex", info.isSex());
            playerMap.put("country", info.getCountry().getName());
            playerMap.put("headImg", info.getHeadImgName());
            playerMap.put("skills", info.getSkillName());
            result.add(playerMap);
        }

        return gson.toJson(result);
    }

    private String getPlayerList() {
        List<AbstractPlayer> players = GameManager.getInstance().getPlayerList();
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();

        for (AbstractPlayer player : players) {
            result.add(playerToMap(player));
        }

        return gson.toJson(result);
    }

    private String getPlayerInfo(String playerId) {
        PlayerInfo info = ConfigLoader.loadPlayerInfo(playerId);
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("id", playerId);
        result.put("name", info.getName());
        result.put("maxHP", info.getMaxHP());
        result.put("sex", info.isSex() ? "男" : "女");
        result.put("country", info.getCountry().getName());
        result.put("headImg", info.getHeadImgName());
        result.put("skills", info.getSkillName());
        result.put("immuneCards", info.getImmuneCard());
        return gson.toJson(result);
    }

    private String getCardTypes() {
        List<Map<String, Object>> cards = new ArrayList<Map<String, Object>>();

        addCardType(cards, "杀", 1, "基础牌");
        addCardType(cards, "闪", 2, "基础牌");
        addCardType(cards, "桃", 3, "基础牌");
        addCardType(cards, "决斗", 10, "锦囊牌");
        addCardType(cards, "乐不思蜀", 20, "延时锦囊");
        addCardType(cards, "借刀杀人", 30, "锦囊牌");
        addCardType(cards, "无懈可击", 40, "锦囊牌");
        addCardType(cards, "桃园结义", 50, "锦囊牌");
        addCardType(cards, "万箭齐发", 60, "锦囊牌");
        addCardType(cards, "闪电", 70, "延时锦囊");
        addCardType(cards, "南蛮入侵", 80, "锦囊牌");
        addCardType(cards, "无中生有", 90, "锦囊牌");
        addCardType(cards, "五谷丰登", 100, "锦囊牌");
        addCardType(cards, "过河拆桥", 110, "锦囊牌");
        addCardType(cards, "顺手牵羊", 120, "锦囊牌");

        return gson.toJson(cards);
    }

    private void addCardType(List<Map<String, Object>> list, String name, int type, String category) {
        Map<String, Object> card = new HashMap<String, Object>();
        card.put("name", name);
        card.put("type", type);
        card.put("category", category);
        list.add(card);
    }

    private String getGameState() {
        Map<String, Object> state = new HashMap<String, Object>();
        GameManager gm = GameManager.getInstance();

        state.put("gameOver", gm.isGameOver());
        state.put("gameOverMessage", gm.getGameOverMessage());
        state.put("playerCount", gm.getPlayerList().size());
        state.put("initialized", gameInitialized);

        List<Map<String, Object>> players = new ArrayList<Map<String, Object>>();
        for (AbstractPlayer p : gm.getPlayerList()) {
            players.add(playerToMap(p));
        }
        state.put("players", players);

        return gson.toJson(state);
    }

    private String getMessages() {
        List<String> messages = new ArrayList<String>(messageBuffer);
        messageBuffer.clear();
        return gson.toJson(messages);
    }

    private String initGame(Map<String, Object> request) {
        GameManager.reset();
        messageBuffer.clear();

        @SuppressWarnings("unchecked")
        List<String> selectedPlayers = (List<String>) request.get("players");
        if (selectedPlayers == null || selectedPlayers.isEmpty()) {
            selectedPlayers = new ArrayList<String>();
            selectedPlayers.add("liubei");
            selectedPlayers.add("guanyu");
            selectedPlayers.add("zhangfei");
            selectedPlayers.add("zhugeliang");
            selectedPlayers.add("caocao");
        }

        List<AbstractPlayer> players = new ArrayList<AbstractPlayer>();
        for (int i = 0; i < selectedPlayers.size(); i++) {
            String playerId = selectedPlayers.get(i);
            Player player = new Player(playerId);

            if (i == 0) {
                player.getState().setId(Identity.ZHUGONG);
            } else if (i == 1) {
                player.getState().setId(Identity.ZHONGCHEN);
            } else if (i == 2) {
                player.getState().setId(Identity.NEIJIAN);
            } else {
                player.getState().setId(Identity.FANZEI);
            }

            if (i > 0) {
                player.getState().setAI(true);
            }

            players.add(player);
        }

        for (int i = 0; i < players.size(); i++) {
            if (i < players.size() - 1) {
                players.get(i).setNextPlayer(players.get(i + 1));
            } else {
                players.get(i).setNextPlayer(players.get(0));
            }
        }

        List<AbstractCard> deck = CardFactory.createCards();
        for (AbstractPlayer player : players) {
            List<AbstractCard> handCards = new ArrayList<AbstractCard>();
            for (int j = 0; j < 4 && !deck.isEmpty(); j++) {
                handCards.add(deck.remove(0));
            }
            player.getState().setCardList(handCards);
        }

        GameManager.getInstance().setPlayerList(players);
        GameManager.getInstance().setCardList(deck);

        gameInitialized = true;
        messageBuffer.add("游戏初始化完成！");
        messageBuffer.add("玩家列表:");
        for (AbstractPlayer p : players) {
            messageBuffer.add("  " + p.getInfo().getName() + " (" + p.getState().getId().getName() + ")");
        }

        return createSuccessResponse("游戏初始化成功");
    }

    private String startGame() {
        if (!gameInitialized) {
            return createErrorResponse("游戏未初始化，请先调用 /api/game/init");
        }

        new Thread(new Runnable() {
            @Override
            public void run() {
                GameManager.getInstance().startGame();
            }
        }).start();

        return createSuccessResponse("游戏已开始");
    }

    private String handleAction(Map<String, Object> request) {
        String action = (String) request.get("action");
        if (action == null) {
            return createErrorResponse("缺少action参数");
        }

        messageBuffer.add("执行动作: " + action);
        return createSuccessResponse("动作已接收");
    }

    private Map<String, Object> playerToMap(AbstractPlayer player) {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("name", player.getInfo().getName());
        map.put("maxHP", player.getInfo().getMaxHP());
        map.put("curHP", player.getState().getCurHP());
        map.put("country", player.getInfo().getCountry().getName());
        map.put("identity", player.getState().getId() != null ? player.getState().getId().getName() : "未知");
        map.put("isAI", player.getState().isAI());
        map.put("isDead", player.getState().isDead());
        map.put("handCardCount", player.getState().getCardList().size());
        map.put("stageNum", player.getStageNum());
        map.put("headImg", player.getInfo().getHeadImgName());

        List<Map<String, Object>> handCards = new ArrayList<Map<String, Object>>();
        for (AbstractCard card : player.getState().getCardList()) {
            Map<String, Object> cardMap = new HashMap<String, Object>();
            cardMap.put("name", card.getName());
            cardMap.put("type", card.getType());
            cardMap.put("number", card.getNumber());
            cardMap.put("color", card.getColor() != null ? card.getColor().getName() : "未知");
            handCards.add(cardMap);
        }
        map.put("handCards", handCards);

        return map;
    }

    private String createSuccessResponse(String message) {
        Map<String, Object> response = new HashMap<String, Object>();
        response.put("success", true);
        response.put("message", message);
        return gson.toJson(response);
    }

    private String createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<String, Object>();
        response.put("success", false);
        response.put("message", message);
        return gson.toJson(response);
    }

    private String readRequestBody(HttpExchange exchange) throws Exception {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        return sb.toString();
    }
}
