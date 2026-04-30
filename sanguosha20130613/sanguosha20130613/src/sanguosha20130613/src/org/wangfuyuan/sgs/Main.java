package org.wangfuyuan.sgs;

import org.wangfuyuan.sgs.family.Family;
import org.wangfuyuan.sgs.family.FamilyManagement;
import org.wangfuyuan.sgs.family.FamilyRole;
import org.wangfuyuan.sgs.gui.Frame_Main;
import org.wangfuyuan.sgs.gui.start.Frame_Load;
/**
 * �������
 * 
 * @author wangfuyuan
 * @authorID ˮ�·�˪��
 * @version alpha-0.5.11
 */
public class Main {
	public static String version = "alpha-0.5.11";
	//�Ƿ���ɼ���
	public static boolean isFinished;
	
	public static void main(String[] args) {
		initDefaultFamilies();
		
		new Thread(new Runnable() {
			@Override
			public void run() {				
				//��������
				new Frame_Load();
			}
		}).start();
		//������
		new Frame_Main();
	}
	
	private static void initDefaultFamilies() {
		FamilyManagement fm = FamilyManagement.getInstance();
		
		Family family1 = fm.createFamily("三国英豪", "leader_001", "曹操");
		if (family1 != null) {
			family1.addMember("member_001", "夏侯惇");
			family1.addMember("member_002", "司马懿");
			family1.addMember("member_003", "郭嘉");
			family1.setMemberRole("member_001", FamilyRole.ELDER);
			family1.addSharedHero("caocao");
			family1.addSharedHero("simayi");
			family1.addExp(1500);
			family1.getChatRoom().addMessage("曹操", "欢迎大家加入三国英豪家族！");
			family1.getChatRoom().addMessage("夏侯惇", "族长好！我来报到了！");
			family1.getChatRoom().addMessage("系统", "家族升级到2级！成员上限增加到25人");
		}
		
		Family family2 = fm.createFamily("蜀汉忠义", "leader_002", "刘备");
		if (family2 != null) {
			family2.addMember("member_004", "关羽");
			family2.addMember("member_005", "张飞");
			family2.addMember("member_006", "诸葛亮");
			family2.addMember("member_007", "赵云");
			family2.setMemberRole("member_004", FamilyRole.ELDER);
			family2.setMemberRole("member_006", FamilyRole.ELDER);
			family2.addSharedHero("liubei");
			family2.addSharedHero("guanyu");
			family2.addSharedHero("zhugeliang");
			family2.addExp(2500);
			family2.getChatRoom().addMessage("刘备", "匡扶汉室，还于旧都！");
			family2.getChatRoom().addMessage("关羽", "某愿效犬马之劳！");
			family2.getChatRoom().addMessage("张飞", "俺也一样！");
		}
		
		Family family3 = fm.createFamily("江东霸业", "leader_003", "孙权");
		if (family3 != null) {
			family3.addMember("member_008", "周瑜");
			family3.addMember("member_009", "甘宁");
			family3.setMemberRole("member_008", FamilyRole.ELDER);
			family3.addSharedHero("sunquan");
			family3.addSharedHero("zhouyu");
			family3.getChatRoom().addMessage("孙权", "江东基业，三世经营！");
			family3.getChatRoom().addMessage("周瑜", "既生瑜，何生亮...");
		}
		
		Family family4 = fm.createFamily("乱世群雄", "leader_004", "吕布");
		if (family4 != null) {
			family4.addMember("member_010", "貂蝉");
			family4.addMember("member_011", "华佗");
			family4.addSharedHero("lvbu");
			family4.getChatRoom().addMessage("吕布", "人中吕布，马中赤兔！");
		}
		
		System.out.println("默认家族初始化完成，共创建 " + fm.getFamilyCount() + " 个家族");
	}
}
