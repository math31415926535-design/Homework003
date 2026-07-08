
import java.sql.*;

public class UpdateEffectData {
    static final String URL = "jdbc:mysql://localhost:3306/homework03?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Taipei";
    static final String USER = "root";
    static final String PASSWORD = "1234";
    static Object[][] rows = new Object[][]{
        {1,"EF001","行動值獲得","GAIN_ACTION","行動結束後保留或獲得行動值",13},
        {2,"EF002","多段攻擊","MULTI_HIT","一次技能分成多段命中並各自結算",2},
        {3,"EF003","物理穿透","PHYSICAL_PENETRATION","本次技能額外忽略目標物理防禦",3},
        {4,"EF004","爆擊率加成","CRITICAL_RATE_BONUS","本次技能提高爆擊機率",4},
        {5,"EF005","斬殺傷害","EXECUTE_DAMAGE","目標生命較低時提高本次技能傷害",5},
        {6,"EF006","造成傷害","DEAL_DAMAGE","依技能威力立即造成傷害",1},
        {7,"EF007","恢復生命","RECOVER_HP","依技能威力立即恢復生命",6},
        {8,"EF008","恢復魔力","RECOVER_MP","立即恢復魔力",7},
        {9,"EF009","傷害吸血","RECOVER_HP_BY_DAMAGE","依造成傷害恢復生命",8},
        {10,"EF010","傷害回魔","RECOVER_MP_BY_DAMAGE","依造成傷害恢復魔力",9},
        {11,"EF011","獲得護盾","ADD_SHIELD","立即獲得護盾",10},
        {12,"EF012","移除護盾","REMOVE_SHIELD","移除目標護盾",11},
        {13,"EF013","破壞護盾","BREAK_SHIELD","對護盾造成額外破壞",12},
        {14,"EF014","降低行動值","REDUCE_ACTION","降低目標行動值",14},
        {15,"EF015","設定行動值","SET_ACTION","直接設定目標行動值",15},
        {16,"EF016","額外回合","EXTRA_TURN","獲得額外行動機會",16},
        {17,"EF017","套用增益","APPLY_BUFF","套用正面狀態",17},
        {18,"EF018","套用弱化","APPLY_DEBUFF","套用負面狀態",18},
        {19,"EF019","移除增益","REMOVE_BUFF","移除正面狀態",19},
        {20,"EF020","移除弱化","REMOVE_DEBUFF","移除負面狀態",20},
        {21,"EF021","淨化","CLEANSE","移除自身負面狀態",21},
        {22,"EF022","驅散","DISPEL","移除目標正面狀態",22},
        {23,"EF023","消耗生命","COST_HP","施放技能時消耗生命",23},
        {24,"EF024","消耗魔力","COST_MP","施放技能時消耗魔力",24}
    };
    public static void main(String[] args) throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        conn.setAutoCommit(false);
        PreparedStatement ps = conn.prepareStatement(
            "insert into effect(id,effect_id,effect_name,effect_type,effect_description,icon_index) " +
            "values(?,?,?,?,?,?) on duplicate key update effect_id=values(effect_id)," +
            "effect_name=values(effect_name),effect_type=values(effect_type)," +
            "effect_description=values(effect_description),icon_index=values(icon_index)");
        for(int i=0;i<rows.length;i++){
            ps.setInt(1, ((Integer)rows[i][0]).intValue());
            ps.setString(2, (String)rows[i][1]);
            ps.setString(3, (String)rows[i][2]);
            ps.setString(4, (String)rows[i][3]);
            ps.setString(5, (String)rows[i][4]);
            ps.setInt(6, ((Integer)rows[i][5]).intValue());
            ps.executeUpdate();
        }
        Statement st = conn.createStatement();
        st.executeUpdate("alter table effect auto_increment=25");
        ResultSet rs = st.executeQuery("select count(*) from effect");
        rs.next();
        int count = rs.getInt(1);
        conn.commit();
        conn.close();
        System.out.println("effect_count=" + count);
    }
}
