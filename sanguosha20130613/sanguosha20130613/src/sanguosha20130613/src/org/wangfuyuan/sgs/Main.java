package org.wangfuyuan.sgs;

import org.wangfuyuan.sgs.family.Family;
import org.wangfuyuan.sgs.family.FamilyManagement;
import org.wangfuyuan.sgs.family.FamilyRole;
import org.wangfuyuan.sgs.gui.Frame_Main;
import org.wangfuyuan.sgs.gui.start.Frame_Load;
/**
 * You Xi Qi Dong Zhu Lei
 * 
 * @author wangfuyuan
 * @version alpha-0.5.11
 */
public class Main {
	public static String version = "alpha-0.5.11";
	//You Xi Shi Fou Jie Shu
	public static boolean isFinished;
	
	public static void main(String[] args) {
		initDefaultFamilies();
		
		new Thread(new Runnable() {
			@Override
			public void run() {				
				//Jia Zai Jie Mian
				new Frame_Load();
			}
		}).start();
		//Zhu Jie Mian
		new Frame_Main();
	}
	
	private static void initDefaultFamilies() {
		FamilyManagement fm = FamilyManagement.getInstance();
		
		Family family1 = fm.createFamily("\u4e09\u56fd\u82f1\u8c6a", "leader_001", "\u66f9\u64cd");
		if (family1 != null) {
			family1.addMember("member_001", "\u590f\u4faf\u6084");
			family1.addMember("member_002", "\u53f8\u9a6c\u6bc5");
			family1.addMember("member_003", "\u90ed\u5609");
			family1.setMemberRole("member_001", FamilyRole.ELDER);
			family1.addSharedHero("caocao");
			family1.addSharedHero("simayi");
			family1.addExp(1500);
			family1.getChatRoom().addMessage("leader_001", "\u66f9\u64cd", "\u6b22\u8fce\u5927\u5bb6\u52a0\u5165\u4e09\u56fd\u82f1\u8c6a\u5bb6\u65cf\uff01");
			family1.getChatRoom().addMessage("member_001", "\u590f\u4faf\u6084", "\u65cf\u957f\u597d\uff0c\u6211\u6765\u52a9\u4f60\u4e00\u7edf\u5929\u4e0b\uff01");
			family1.getChatRoom().addMessage("system", "\u7cfb\u7edf", "\u5bb6\u65cf\u7b49\u7ea7\u5347\u7ea7\u52302\u7ea7\uff0c\u6210\u5458\u4e0a\u9650\u589e\u52a0\u523025\u4eba");
		}
		
		Family family2 = fm.createFamily("\u8700\u6c49\u5fe0\u4e49", "leader_002", "\u5218\u5907");
		if (family2 != null) {
			family2.addMember("member_004", "\u5173\u7fbd");
			family2.addMember("member_005", "\u5f20\u98de");
			family2.addMember("member_006", "\u8bf8\u845b\u4eae");
			family2.addMember("member_007", "\u8d75\u4e91");
			family2.setMemberRole("member_004", FamilyRole.ELDER);
			family2.setMemberRole("member_006", FamilyRole.ELDER);
			family2.addSharedHero("liubei");
			family2.addSharedHero("guanyu");
			family2.addSharedHero("zhugeliang");
			family2.addExp(2500);
			family2.getChatRoom().addMessage("leader_002", "\u5218\u5907", "\u6c49\u5ba4\u4e2d\u5174\uff0c\u4eba\u4eba\u6709\u8d23\uff01");
			family2.getChatRoom().addMessage("member_004", "\u5173\u7fbd", "\u67d0\u613f\u6548\u72ac\u9a6c\u4e4b\u52b3\uff01");
			family2.getChatRoom().addMessage("member_005", "\u5f20\u98de", "\u5b54\u4e5f\u4e00\u6837\uff01");
		}
		
		Family family3 = fm.createFamily("\u6c5f\u4e1c\u9738\u4e1a", "leader_003", "\u5b59\u6743");
		if (family3 != null) {
			family3.addMember("member_008", "\u5468\u745c");
			family3.addMember("member_009", "\u7518\u5b81");
			family3.setMemberRole("member_008", FamilyRole.ELDER);
			family3.addSharedHero("sunquan");
			family3.addSharedHero("zhouyu");
			family3.getChatRoom().addMessage("leader_003", "\u5b59\u6743", "\u6c5f\u4e1c\u9738\u4e1a\uff0c\u9700\u8981\u5927\u5bb6\u5171\u540c\u7ecf\u8425\uff01");
			family3.getChatRoom().addMessage("member_008", "\u5468\u745c", "\u65e2\u751f\u745c\uff0c\u4f55\u751f\u4eae...");
		}
		
		Family family4 = fm.createFamily("\u4e71\u4e16\u7fa4\u96c4", "leader_004", "\u5415\u5e03");
		if (family4 != null) {
			family4.addMember("member_010", "\u8c82\u8749");
			family4.addMember("member_011", "\u534e\u4ed7");
			family4.addSharedHero("lvbu");
			family4.getChatRoom().addMessage("leader_004", "\u5415\u5e03", "\u4eba\u4e2d\u5415\u5e03\uff0c\u9a6c\u4e2d\u8d64\u5154\uff01");
		}
		
		System.out.println("\u9ed8\u8ba4\u5bb6\u65cf\u521d\u59cb\u5316\u5b8c\u6210\uff0c\u5171\u521b\u5efa " + fm.getFamilyCount() + " \u4e2a\u5bb6\u65cf");
	}
}
