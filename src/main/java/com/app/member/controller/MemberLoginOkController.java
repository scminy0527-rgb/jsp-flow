package com.app.member.controller;

import java.io.IOException;
import java.util.Optional;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.app.Action;
import com.app.Result;
import com.app.dao.MemberDAO;
import com.app.vo.MemberVO;

public class MemberLoginOkController implements Action {

	@Override
	public Result excute(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
		Result result = new Result();
		MemberDAO memberDAO = new MemberDAO();
		MemberVO memberVO = new MemberVO();
		
//		서버 저장소 (서버에서 언제든지 사용할 수 있는 값)
//		어느 경로 에서든지 세션을 통해서 값을 가져올 수 있음
		HttpSession session = req.getSession();
		
		String memberEmail = req.getParameter("memberEmail");
		String memberPassword = req.getParameter("memberPassword");
		
//		회원이 입력한 아이디 비밀번호를 일단 VO 에 담기
		memberVO.setMemberEmail(memberEmail);
		memberVO.setMemberPassword(memberPassword);
		
//		회원 여부 검사 (입력한 이메일 토대로 찾는 쿼리)
		if(memberDAO.existsByMemberEmail(memberEmail) == 0) {
			result.setRedirect(true);
			result.setPath("/flow/login.member?flag=memberEmail");
			return result;
		}
		Optional<MemberVO> foundMember = memberDAO.findMemberByMemberEmailAndMemberPassword(memberVO);
		MemberVO loginMember = null;
		
//		비밀번호 틀린 상황 (일단 위에서 안된거면 비번이 틀린거임)
		if(!foundMember.isPresent()) {
			result.setPath("/flow/login.member?flag=memberPassword");
			result.setRedirect(true);
			return result;
		}
		
		loginMember = foundMember.get();
		result.setRedirect(true);
		result.setPath("/flow/my-page.member");
		
//		비밀번호가 일치 한다면
//		1. 회원 정보를 서버 저장소에 저장
		session.setAttribute("memberEmail", loginMember.getMemberEmail());
		
		return result;
	}
}
