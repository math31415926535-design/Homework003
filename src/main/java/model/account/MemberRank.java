package model.account;

public class MemberRank {

	private int id;
	private String member_rank_id;
	private String member_rank;

	public MemberRank() {
	}

	public MemberRank(String member_rank_id, String member_rank) {
		this.member_rank_id = member_rank_id;
		this.member_rank = member_rank;
	}

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_member_rank_id() {
		return member_rank_id;
	}

	public void set_member_rank_id(String member_rank_id) {
		this.member_rank_id = member_rank_id;
	}

	public String get_member_rank() {
		return member_rank;
	}

	public void set_member_rank(String member_rank) {
		this.member_rank = member_rank;
	}
}
