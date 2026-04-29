package org.wangfuyuan.sgs.config;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.wangfuyuan.sgs.core.data.enums.Colors;
import org.wangfuyuan.sgs.core.data.enums.Country;
import org.wangfuyuan.sgs.core.player.PlayerInfo;

public class ConfigLoader {
    private static Map<String, PlayerInfo> playerCache = new HashMap<String, PlayerInfo>();
    private static Map<Integer, CardConfig> cardCache = new HashMap<Integer, CardConfig>();

    public static PlayerInfo loadPlayerInfo(String playerId) {
        if (playerCache.containsKey(playerId)) {
            return playerCache.get(playerId);
        }

        PlayerInfo info = new PlayerInfo();
        try {
            InputStream is = ConfigLoader.class.getClassLoader()
                    .getResourceAsStream("config/character.xml");
            if (is == null) {
                System.err.println("无法找到配置文件: config/character.xml");
                return getDefaultPlayerInfo();
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(is);
            doc.getDocumentElement().normalize();

            NodeList nodeList = doc.getElementsByTagName("character");
            for (int i = 0; i < nodeList.getLength(); i++) {
                Element element = (Element) nodeList.item(i);
                String id = element.getAttribute("id");
                if (id.equals(playerId)) {
                    info = parsePlayerInfo(element);
                    playerCache.put(playerId, info);
                    break;
                }
            }
            is.close();
        } catch (Exception e) {
            e.printStackTrace();
            return getDefaultPlayerInfo();
        }
        return info;
    }

    private static PlayerInfo parsePlayerInfo(Element element) {
        PlayerInfo info = new PlayerInfo();

        info.setName(getElementText(element, "name"));
        info.setSex(Boolean.parseBoolean(getElementText(element, "sex")));
        info.setCountry(Country.valueOf(getElementText(element, "country")));
        info.setMaxHP(Integer.parseInt(getElementText(element, "maxhp")));
        info.setHeadImgName(getElementText(element, "headimg"));

        String immuneCardStr = getElementText(element, "immuneCard");
        if (immuneCardStr != null && !immuneCardStr.isEmpty()) {
            String[] cards = immuneCardStr.split(",");
            for (String card : cards) {
                if (!card.trim().isEmpty()) {
                    info.getImmuneCard().add(Integer.parseInt(card.trim()));
                }
            }
        }

        Element skillElement = (Element) element.getElementsByTagName("skill").item(0);
        if (skillElement != null) {
            NodeList skillNodes = skillElement.getChildNodes();
            for (int i = 0; i < skillNodes.getLength(); i++) {
                if (skillNodes.item(i) instanceof Element) {
                    Element skillChild = (Element) skillNodes.item(i);
                    if ("active".equals(skillChild.getNodeName())) {
                        String skillName = skillChild.getTextContent().trim();
                        if (!skillName.isEmpty()) {
                            info.getSkillName().add(skillName);
                        }
                    }
                }
            }
        }

        return info;
    }

    private static String getElementText(Element parent, String tagName) {
        NodeList list = parent.getElementsByTagName(tagName);
        if (list.getLength() > 0) {
            return list.item(0).getTextContent().trim();
        }
        return "";
    }

    private static PlayerInfo getDefaultPlayerInfo() {
        PlayerInfo info = new PlayerInfo();
        info.setName("未知武将");
        info.setMaxHP(4);
        info.setSex(true);
        info.setCountry(Country.WEI);
        return info;
    }

    public static List<String> getSkillList(String playerId) {
        List<String> skills = new ArrayList<String>();
        try {
            InputStream is = ConfigLoader.class.getClassLoader()
                    .getResourceAsStream("config/character.xml");
            if (is == null) {
                return skills;
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(is);
            doc.getDocumentElement().normalize();

            NodeList nodeList = doc.getElementsByTagName("character");
            for (int i = 0; i < nodeList.getLength(); i++) {
                Element element = (Element) nodeList.item(i);
                String id = element.getAttribute("id");
                if (id.equals(playerId)) {
                    Element skillElement = (Element) element.getElementsByTagName("skill").item(0);
                    if (skillElement != null) {
                        NodeList skillNodes = skillElement.getChildNodes();
                        for (int j = 0; j < skillNodes.getLength(); j++) {
                            if (skillNodes.item(j) instanceof Element) {
                                Element skillChild = (Element) skillNodes.item(j);
                                String skillText = skillChild.getTextContent().trim();
                                if (!skillText.isEmpty()) {
                                    skills.add(skillText);
                                }
                            }
                        }
                    }
                    break;
                }
            }
            is.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return skills;
    }

    public static List<String> getAllPlayerIds() {
        List<String> ids = new ArrayList<String>();
        try {
            InputStream is = ConfigLoader.class.getClassLoader()
                    .getResourceAsStream("config/character.xml");
            if (is == null) {
                return ids;
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(is);
            doc.getDocumentElement().normalize();

            NodeList nodeList = doc.getElementsByTagName("character");
            for (int i = 0; i < nodeList.getLength(); i++) {
                Element element = (Element) nodeList.item(i);
                String id = element.getAttribute("id");
                ids.add(id);
            }
            is.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ids;
    }

    public static CardConfig getCardConfig(int typeId) {
        if (cardCache.containsKey(typeId)) {
            return cardCache.get(typeId);
        }

        CardConfig config = new CardConfig();
        try {
            InputStream is = ConfigLoader.class.getClassLoader()
                    .getResourceAsStream("config/card.xml");
            if (is == null) {
                return config;
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(is);
            doc.getDocumentElement().normalize();

            NodeList nodeList = doc.getElementsByTagName("card");
            for (int i = 0; i < nodeList.getLength(); i++) {
                Element element = (Element) nodeList.item(i);
                String idStr = element.getAttribute("id");
                int id = Integer.parseInt(idStr);
                if (id == typeId) {
                    config = parseCardConfig(element);
                    cardCache.put(typeId, config);
                    break;
                }
            }
            is.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return config;
    }

    private static CardConfig parseCardConfig(Element element) {
        CardConfig config = new CardConfig();

        config.setClazz(element.getAttribute("class"));
        config.setCardType(element.getAttribute("cardtype"));
        config.setName(getElementText(element, "name"));
        config.setType(Integer.parseInt(getElementText(element, "type")));
        config.setTargetType(Integer.parseInt(getElementText(element, "targetType")));
        config.setNeedRange(Boolean.parseBoolean(getElementText(element, "needRange")));
        config.setImg(getElementText(element, "img"));
        config.setEfImg(getElementText(element, "ef_img"));

        if ("equipment".equals(config.getCardType())) {
            config.setAtt(Integer.parseInt(getElementText(element, "att")));
            config.setDef(Integer.parseInt(getElementText(element, "def")));
            config.setEqType(getElementText(element, "eqType"));
        }

        return config;
    }

    public static Properties loadCardList() {
        Properties props = new Properties();
        try {
            InputStream is = ConfigLoader.class.getClassLoader()
                    .getResourceAsStream("config/cardlist.properties");
            if (is != null) {
                props.load(is);
                is.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return props;
    }

    public static class CardConfig {
        private String clazz;
        private String cardType;
        private String name;
        private int type;
        private int targetType;
        private boolean needRange;
        private String img;
        private String efImg;
        private int att;
        private int def;
        private String eqType;

        public String getClazz() {
            return clazz;
        }

        public void setClazz(String clazz) {
            this.clazz = clazz;
        }

        public String getCardType() {
            return cardType;
        }

        public void setCardType(String cardType) {
            this.cardType = cardType;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public int getTargetType() {
            return targetType;
        }

        public void setTargetType(int targetType) {
            this.targetType = targetType;
        }

        public boolean isNeedRange() {
            return needRange;
        }

        public void setNeedRange(boolean needRange) {
            this.needRange = needRange;
        }

        public String getImg() {
            return img;
        }

        public void setImg(String img) {
            this.img = img;
        }

        public String getEfImg() {
            return efImg;
        }

        public void setEfImg(String efImg) {
            this.efImg = efImg;
        }

        public int getAtt() {
            return att;
        }

        public void setAtt(int att) {
            this.att = att;
        }

        public int getDef() {
            return def;
        }

        public void setDef(int def) {
            this.def = def;
        }

        public String getEqType() {
            return eqType;
        }

        public void setEqType(String eqType) {
            this.eqType = eqType;
        }
    }
}
