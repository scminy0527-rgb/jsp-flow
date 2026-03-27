package com.app.product.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.app.Action;
import com.app.Result;
import com.app.dao.ProductDAO;
import com.app.vo.ProductVO;

public class ProductUpdateController implements Action {

	@Override
	public Result excute(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
		Result result = new Result();
		Long id = Long.parseLong(req.getParameter("id"));
		ProductDAO productDAO = new ProductDAO();
		ProductVO productVO = productDAO.findById(id).orElseThrow(RuntimeException::new);
		req.setAttribute("product", productVO);
		
		result.setPath("/product/update.jsp");
		return result;
	}

}
