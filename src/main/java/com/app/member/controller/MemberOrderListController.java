package com.app.member.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.app.Action;
import com.app.Result;
import com.app.dao.MemberDAO;
import com.app.dao.OrderDAO;

public class MemberOrderListController implements Action {

	@Override
	public Result excute(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
		Result result = new Result();
		HttpSession session = req.getSession();
		MemberDAO memberDAO = new MemberDAO();
		OrderDAO orderDAO = new OrderDAO();
		String memberEmail = (String)session.getAttribute("memberEmail");
		Long memberId = memberDAO.selectIdByMemberEmail(memberEmail);
		
//		해당 유저의 주문건 만을 가져 와서 화면에 뿌려줘야 함 join
		req.setAttribute("orders", orderDAO.findAllByMemberId(memberId));
		
//		어디로 갈지 (포워드)
		result.setPath("/member/order-list.jsp");
		
		return result;
	}
}
