package com.app.dao;

import java.util.List;
import java.util.Optional;

import org.apache.ibatis.session.SqlSession;

import com.app.dto.OrderDTO;
import com.app.mybatis.config.MyBatisConfig;
import com.app.vo.OrderVO;

public class OrderDAO {
	private SqlSession sqlSession;
	
	public OrderDAO() {
		sqlSession = MyBatisConfig.getSqlSessionFactory().openSession(true);
	}
	
	public void save(OrderVO orderVO) {
		sqlSession.insert("order.insert", orderVO);
	}
	
	public List<OrderDTO> findAll() {
		return sqlSession.selectList("order.selectAll");
	}
	
	public Optional<OrderDTO> find(Long id) {
		OrderDTO orderDTO = sqlSession.selectOne("order.select", id);
		return Optional.ofNullable(orderDTO);
	}
	
	public void cancel(Long id) {
		sqlSession.delete("order.cancel", id);
	}
	
	public List<OrderDTO> findAllByMemberId(Long id) {
		return sqlSession.selectList("order.findAllByMemberId", id);
	}
}
