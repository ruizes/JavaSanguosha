package org.wangfuyuan.sgs.core.player;

import org.wangfuyuan.sgs.config.ConfigLoader;
import org.wangfuyuan.sgs.core.skill.SkillIF;

public class Player extends AbstractPlayer {
    public Player(String name) {
        super();
        this.info = ConfigLoader.loadPlayerInfo(name);
        initial();
        loadSkills(name);
    }

    @Override
    public void loadSkills(String name) {
        java.util.List<String> skillList = ConfigLoader.getSkillList(name);
        for (String skillName : skillList) {
            try {
                Class<?> skillClass = Class.forName(skillName);
                java.lang.reflect.Constructor<?> constructor = skillClass.getConstructor(AbstractPlayer.class);
                Object skillObj = constructor.newInstance(this);

                if (skillObj instanceof SkillIF) {
                    this.getState().getSkill().add((SkillIF) skillObj);
                }
            } catch (Exception e) {
                System.out.println("加载技能失败: " + skillName);
                e.printStackTrace();
            }
        }
    }
}
