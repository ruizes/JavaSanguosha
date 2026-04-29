package org.wangfuyuan.sgs.skills.active;

import javax.swing.SwingUtilities;

import org.wangfuyuan.sgs.card.AbstractCard;
import org.wangfuyuan.sgs.card.base.Card_Sha;
import org.wangfuyuan.sgs.data.constant.Const_Game;
import org.wangfuyuan.sgs.data.enums.Identity;
import org.wangfuyuan.sgs.gui.main.Panel_Control;
import org.wangfuyuan.sgs.gui.main.Panel_HandCards;
import org.wangfuyuan.sgs.player.AbstractPlayer;
import org.wangfuyuan.sgs.service.ViewManagement;
import org.wangfuyuan.sgs.skills.SkillIF;

public class LiuBei_JiJiang_Boss implements Runnable, SkillIF {
	AbstractPlayer player;
	Panel_Control pc;
	boolean isRequestUse;

	public LiuBei_JiJiang_Boss(AbstractPlayer player) {
		this.player = player;
	}

	@Override
	public void run() {
		if (player.getState().getId() != Identity.ZHUGONG) {
			ViewManagement.getInstance().printBattleMsg(player.getInfo().getName() + " is not Lord, cannot use JiJiang!");
			synchronized (player.getProcess()) {
				player.getState().setRes(0);
				player.refreshView();
				while (!player.getState().isRequest()) {
					player.getProcess().notify();
					break;
				}
			}
			return;
		}
		pc = (Panel_Control) player.getPanel();
		if (player.getState().isRequest()) {
			isRequestUse = true;
		}
		SwingUtilities.invokeLater(ask);
		while (true) {
			if (player.getState().getRes() == Const_Game.OK) {
				for (AbstractPlayer p : player.getSameCountryPlayers()) {
					if (p.getRequest().requestSha()) {
						AbstractCard c = p.getState().getUsedCard().get(0);
						player.getState().getUsedCard().add(0, c);
						if (isRequestUse) {
							player.getState().setRes(Const_Game.SHA);
							try {
								Thread.sleep(1000);
							} catch (InterruptedException e) {
								e.printStackTrace();
							}
						} else {
							new Card_Sha().executeSha(player, pc.getHand()
									.getTarget().getList().get(0));
						}
						break;
					}
				}
				if(isRequestUse){
					player.getState().setRes(Const_Game.REDO);
					return;
				}
				break;
			}
			if (player.getState().getRes() == Const_Game.CANCEL) {
				break;
			}
		}


		synchronized (player.getProcess()) {
			player.getState().setRes(0);
			player.refreshView();
			while(!player.getState().isRequest()){
				player.getProcess().notify();
				break;
			}
		}

	}

	@Override
	public String getName() {
		return "JiJiang";
	}

	@Override
	public void init() {
		isRequestUse = false;
	}

	@Override
	public boolean isEnableUse() {
		return false;
	}

	Runnable ask = new Runnable() {

		@Override
		public void run() {

			Panel_HandCards ph = pc.getHand();
			ph.unableToUseCard();
			ph.disableClick();
			ph.enableOKAndCancel();
			if(!isRequestUse){
				new Card_Sha().targetCheck(ph);
			}
		}
	};
}
