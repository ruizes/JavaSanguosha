package org.wangfuyuan.sgs.core.card;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import org.wangfuyuan.sgs.config.ConfigLoader;
import org.wangfuyuan.sgs.core.card.base.Card_Sha;
import org.wangfuyuan.sgs.core.card.base.Card_Shan;
import org.wangfuyuan.sgs.core.card.base.Card_Tao;
import org.wangfuyuan.sgs.core.card.kits.Card_GuoHeChaiQiao;
import org.wangfuyuan.sgs.core.card.kits.Card_JueDou;
import org.wangfuyuan.sgs.core.card.kits.Card_NanManRuQin;
import org.wangfuyuan.sgs.core.card.kits.Card_TaoYuanJieYi;
import org.wangfuyuan.sgs.core.card.kits.Card_WanJianQiFa;
import org.wangfuyuan.sgs.core.card.kits.Card_WuXieKeJi;
import org.wangfuyuan.sgs.core.card.kits.Card_WuZhongShengYou;
import org.wangfuyuan.sgs.core.data.constant.Const_Game;
import org.wangfuyuan.sgs.core.data.enums.Colors;

public class CardFactory {
    public static AbstractCard newCard(String key, String value) {
        int id = Integer.parseInt(key);
        String[] str = value.split(",");
        int colorVal = Integer.parseInt(str[0]);
        Colors color = Colors.fromValue(colorVal);
        int num = Integer.parseInt(str[1]);
        int type = Integer.parseInt(str[2]);

        AbstractCard card = newCard(type);
        card.setId(id);
        card.setNumber(num);
        card.setColor(color);

        return card;
    }

    public static AbstractCard newCard(int typeId) {
        switch (typeId) {
            case Const_Game.SHA:
                return new Card_Sha();
            case Const_Game.SHAN:
                return new Card_Shan();
            case Const_Game.TAO:
                return new Card_Tao();
            case Const_Game.JUEDOU:
                return new Card_JueDou();
            case Const_Game.WUXIEKEJI:
                return new Card_WuXieKeJi();
            case Const_Game.TAOYUANJIEYI:
                return new Card_TaoYuanJieYi();
            case Const_Game.WANJIANQIFA:
                return new Card_WanJianQiFa();
            case Const_Game.NANMANRUQIN:
                return new Card_NanManRuQin();
            case Const_Game.WUZHONGSHENGYOU:
                return new Card_WuZhongShengYou();
            case Const_Game.GUOHECHAIQIAO:
                return new Card_GuoHeChaiQiao();
            default:
                ConfigLoader.CardConfig config = ConfigLoader.getCardConfig(typeId);
                AbstractCard card = createCardFromConfig(config);
                if (card != null) {
                    return card;
                }
                return new Card_Sha();
        }
    }

    private static AbstractCard createCardFromConfig(ConfigLoader.CardConfig config) {
        if (config == null || config.getClazz() == null) {
            return null;
        }
        try {
            Class<?> clazz = Class.forName(config.getClazz());
            return (AbstractCard) clazz.newInstance();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static AbstractCard newCard(int id, int num, Colors color, int typeId) {
        AbstractCard c = newCard(typeId);
        c.setId(id);
        c.setNumber(num);
        c.setColor(color);
        return c;
    }

    public static List<AbstractCard> createCards() {
        List<AbstractCard> cards = new ArrayList<AbstractCard>();
        Properties props = ConfigLoader.loadCardList();

        for (String key : props.stringPropertyNames()) {
            String value = props.getProperty(key);
            AbstractCard card = newCard(key, value);
            if (card != null) {
                cards.add(card);
            }
        }

        java.util.Collections.shuffle(cards);
        return cards;
    }
}
