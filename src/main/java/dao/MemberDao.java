package dao;

import model.account.Member;

public interface MemberDao {

	Member select_by_username_and_password(String username, String password);

	Member select_by_username(String username);

	Member insert(Member member);
}
