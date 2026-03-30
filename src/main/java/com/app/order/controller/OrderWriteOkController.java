package com.app.order.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.app.Action;
import com.app.Result;
import com.app.dao.MemberDAO;
import com.app.dao.OrderDAO;
import com.app.dao.ProductDAO;
import com.app.vo.OrderVO;
import com.app.vo.ProductVO;

public class OrderWriteOkController implements Action {

	@Override
	public Result excute(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
		Result result = new Result();
		MemberDAO memberDAO = new MemberDAO();
		OrderDAO orderDAO = new OrderDAO();
		ProductDAO productDAO = new ProductDAO();
		HttpSession session = req.getSession();
		
		String memberEmail = (String)session.getAttribute("memberEmail");
		Long memberId = memberDAO.selectIdByMemberEmail(memberEmail);
		
		String[] productIds = req.getParameterValues("productId");
		String[] productCounts = req.getParameterValues("productCount");
		
//		해당 과정은 주문 건 별로 주문 내역에 저장 하는거
//		그러면 주문 건 별로 상품의 재고도 줄여야 함
		for(int i = 0; i < productIds.length; i++) {
			OrderVO orderVO = new OrderVO();
			ProductVO productVO = new ProductVO();
			
			Long productId = Long.parseLong(productIds[i]);
			Integer productCount = Integer.parseInt(productCounts[i]);
			
//			주문정보 저장
			orderVO.setProductId(productId);
			orderVO.setOrderCount(productCount);
			orderVO.setMemberId(memberId);
			orderDAO.save(orderVO);
			
//			재고 감소
			productVO.setId(productId);
			productVO.setProductStock(productCount);
			productDAO.decreaseProductStock(productVO);
//			원래는 주문정보 저장 과 재고 감소는 동시에 한번에 이루어지는 트랜젝션으로 해야하긴 함..
		}
		
//		어디로 어떻게
		result.setRedirect(true);
		result.setPath("/flow/list.order");
		
		return result;
	}
}
