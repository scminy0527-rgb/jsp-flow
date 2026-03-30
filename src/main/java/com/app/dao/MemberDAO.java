package com.app.dao;

import java.util.Optional;

import org.apache.ibatis.session.SqlSession;

import com.app.mybatis.config.MyBatisConfig;
import com.app.vo.MemberVO;

//select: 전체 조회
//public void findAll() {}

//select: 단일 조회
//이메일로 아이디를 조회
//by[조건절]
//find[찾아오는 값]
//public void findIdbyMemberEmail(String memberEmail) {}

//아이디와 비밀번호를 받아서 회원을 조회
//public void findMemberByMemberEmailAndMemberPassword(String memberEmail, String memberPassword) {}

public class MemberDAO {
	private SqlSession sqlSession;
	
	public MemberDAO() {
		sqlSession = MyBatisConfig.getSqlSessionFactory().openSession(true);
	}
	public void save(MemberVO memberVO) {
		sqlSession.insert("member.insert", memberVO);
	}
	
	
//	insert -> save
//	selectAll -> findAll
//	select -> findById
//	이메일로 아이디 조회 findIdByMemberEmail
//	by: 조건절
//	find 앞: 찾아오는 값
	
//	findMemberByMemberEmailAndMemberPassword
//	이메일과 비밀번호로 회원을 조회하는 쿼리
	public Optional<MemberVO> findMemberByMemberEmailAndMemberPassword(MemberVO memberVO) {
		return Optional.ofNullable(sqlSession.selectOne("member.selectByMemberEmailAndMemberPassword", memberVO));
	}
	
//	이메일로 회원 여부 조회
	public int existsByMemberEmail(String memberEmail) {
		return sqlSession.selectOne("member.existsByMemberEmail", memberEmail);
	}
	
	public Optional<MemberVO> findByMemberEmail(String memberEmail) {
		return Optional.ofNullable(sqlSession.selectOne("member.selectByMemberEmail", memberEmail));
	}
	
	public Optional<MemberVO> findById(Long id){
		return Optional.ofNullable(sqlSession.selectOne("member.selectById", id));
	}
	
	public Long selectIdByMemberEmail(String memberEmail) {
		return sqlSession.selectOne("member.selectIdByMemberEmail", memberEmail);
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
