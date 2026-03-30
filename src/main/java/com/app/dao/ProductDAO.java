package com.app.dao;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.session.SqlSession;

import com.app.mybatis.config.MyBatisConfig;
import com.app.vo.ProductVO;

public class ProductDAO {
	private SqlSession sqlSession;
	
	public ProductDAO() {
		sqlSession = MyBatisConfig.getSqlSessionFactory().openSession(true);
	}
	
	public void save(ProductVO productVO) {
		sqlSession.insert("product.insert", productVO);
	}
	
//	상품 전체 조회
	public List<ProductVO> findAll() {
		List<ProductVO> products = sqlSession.selectList("product.selectAll");
		return products;
	}
	
//	특정 상품 조회
	public Optional<ProductVO> findById(Long id) {
		ProductVO product = sqlSession.selectOne("product.selectById", id);
		return Optional.ofNullable(product);
	}
	
//	상품 수정
	public void update(ProductVO productVO) {
		sqlSession.update("product.update", productVO);
	}
	
//	상품 삭제
	public void delete(Long id) {
		sqlSession.delete("product.delete", id);
	}
	
//	상품 재고 다운시키기
	public void decreaseProductStock(ProductVO productVO) {
		sqlSession.update("product.decreaseProductStock", productVO);
	}
	
//	상품 재고 올리기
	public void increaseProductStock(ProductVO productVO) {
		sqlSession.update("product.increaseProductStock", productVO);
	}
	
	
	
	
	
}
