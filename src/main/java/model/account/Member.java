package model.account;

public class Member {

	private int id;
	private String username;
	private String password;
	private String name;
	private String member_rank_id = "R002";

	public Member() {
		super();
	}

	public Member(String username, String password, String name) {
		super();
		this.username = username;
		this.password = password;
		this.name = name;
	}

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_username() {
		return username;
	}

	public void set_username(String username) {
		this.username = username;
	}

	public String get_password() {
		return password;
	}

	public void set_password(String password) {
		this.password = password;
	}

	public String get_name() {
		return name;
	}

	public void set_name(String name) {
		this.name = name;
	}

	public String get_member_rank_id() {
		return member_rank_id;
	}

	public void set_member_rank_id(String member_rank_id) {
		this.member_rank_id = member_rank_id;
	}

	public boolean is_admin() {
		return "R001".equals(member_rank_id);
	}
}
