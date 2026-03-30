package com.app.order.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.app.Action;
import com.app.Result;
import com.app.dao.OrderDAO;
import com.app.dao.ProductDAO;
import com.app.dto.OrderDTO;
import com.app.vo.ProductVO;

public class OrderCancelOkController implements Action {

	@Override
	public Result excute(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
		Result result = new Result();
		OrderDAO orderDAO = new OrderDAO();
		ProductDAO productDAO = new ProductDAO();
		ProductVO productVO = new ProductVO();
		
//		취소 하고자 하는 주문의 id 를 일단 받아야 함
		Long id= Long.parseLong(req.getParameter("id"));
		System.out.println("삭제 원하는 주문 아이디: " + id);
		OrderDTO orderDTO = orderDAO.find(id).orElseThrow(RuntimeException::new);
		productVO.setId(orderDTO.getProductId());
		productVO.setProductStock(orderDTO.getOrderCount());
		
//		주문 취소
		orderDAO.cancel(id);
		
//		재고 원복
		productDAO.increaseProductStock(productVO);
		
//		리디렉션
		result.setRedirect(true);
		result.setPath("/flow/order-list.member");
		
		return result;
	}
}
